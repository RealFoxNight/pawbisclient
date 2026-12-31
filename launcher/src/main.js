'use strict';
const { app, BrowserWindow, ipcMain, shell, safeStorage, dialog, nativeImage, clipboard, protocol } = require('electron');
const path = require('node:path');
const fs = require('node:fs');
const { Store } = require('./core/store');
const auth = require('./core/auth');
const { GameManager } = require('./core/game');
const { OPTIONAL_MODS } = require('./core/mods');
const catalog = require('./core/catalog');
const { startBridge } = require('./core/bridge');
const servers = require('./core/servers');
const profile = require('./core/profile');
const modrinth = require('./core/modrinth');
const packs = require('./core/packs');
const crash = require('./core/crash');
const screenshots = require('./core/screenshots');
const updater = require('./core/updater');
const news = require('./core/news');
const partners = require('./core/partners');
const { SkinLibrary, checkSkin, pngFromDataUrl } = require('./core/skins');
const { DiscordPresence, activityFor } = require('./core/discord');
const { PawbisService } = require('./core/pawbis');
const { Profiles, COLORS: PROFILE_COLORS } = require('./core/profiles');
const { request } = require('./core/http');

/** Polar server routes the game may call through the launcher bridge. */
const nowPlaying = require('./core/nowplaying').createNowPlaying();
const GAME_API = [
  ['GET', /^\/v1\/me$/], ['GET', /^\/v1\/me\/coins$/], ['PUT', /^\/v1\/me\/loadout$/], ['POST', /^\/v1\/cosmetics\/buy$/],
  ['GET', /^\/v1\/friends$/], ['POST', /^\/v1\/friends\/(add|accept|remove|invite)$/],
  ['GET', /^\/v1\/social\/[a-z]+$/], ['POST', /^\/v1\/social\/[a-z]+(\/[a-z]+)?$/],
];

const PAWBIS_CONFIG = require('../package.json').pawbis || {};
/** GitHub repository the launcher updates itself from ("owner/name" in package.json > pawbis.updateRepo). */
const UPDATE_REPO = PAWBIS_CONFIG.updateRepo || '';
/** Where the News on the home page comes from (package.json > pawbis.newsUrl). */
const NEWS_URL = PAWBIS_CONFIG.newsUrl || '';
/** The partner servers on Home and the Partners page (package.json > pawbis.partnersUrl). */
const PARTNERS_URL = PAWBIS_CONFIG.partnersUrl || '';
/** The Discord application whose name and "logo" image the status shows (package.json > pawbis.discordClientId). */
const discord = new DiscordPresence(PAWBIS_CONFIG.discordClientId);
/** The Polar server: cosmetics, the badge, friends and settings sync (package.json > pawbis.serverUrl, set by deploy-server.bat). */
const SERVER_URL = PAWBIS_CONFIG.serverUrl || '';

// cosmetics files reach the wardrobe page through this scheme, from the launcher's disk cache
protocol.registerSchemesAsPrivileged([{ scheme: 'polar-cos', privileges: { standard: true, secure: true, supportFetchAPI: true, corsEnabled: true } }]);

if (!app.requestSingleInstanceLock()) {
  app.quit();
  process.exit(0);
}

const ROOT = path.join(app.getPath('appData'), '.polarclient');
// one Polar Client jar per Minecraft version (scripts/bundle-mod.js copies them here)
const MOD_DIR = app.isPackaged ? path.join(process.resourcesPath, 'mod') : path.join(__dirname, '..', 'resources', 'mod');
const bundledJar = (versionId) => path.join(MOD_DIR, catalog.modJarName(versionId));

const store = new Store(ROOT, {
  encrypt: (s) => (safeStorage.isEncryptionAvailable() ? `enc:${safeStorage.encryptString(s).toString('base64')}` : `raw:${s}`),
  decrypt: (s) => (s.startsWith('enc:') ? safeStorage.decryptString(Buffer.from(s.slice(4), 'base64')) : s.replace(/^raw:/, '')),
});

const pawbis = new PawbisService({
  serverUrl: SERVER_URL,
  cacheDir: path.join(ROOT, 'cache', 'cosmetics'),
  account: async () => {
    const { selected } = store.listAccounts();
    return selected ? freshAccount(selected) : null;
  },
  tokens: { get: (uuid) => store.getPolarSession(uuid), set: (uuid, v) => store.setPolarSession(uuid, v) },
  // offline profiles' Polar keys; kept when the profile is removed, so adding it again gets the same name back
  keys: {
    get: (uuid) => (store.getPolarSession(`key:${uuid}`) || {}).key || null,
    set: (uuid, key) => store.setPolarSession(`key:${uuid}`, key ? { key } : null),