// The Pawbis Client server: a Cloudflare Worker. Everything under /v1/ goes to one Durable Object (the Hub), which keeps
// the data in its built-in SQLite database and holds the live connections of players who are online. Other paths are
// static files from ./public (the cosmetics' textures and models, the admin page), which Cloudflare serves for free.
// /discord/interactions is Pawbis Bot, the Discord server's bot: Discord sends it commands and button presses here, and
// another Durable Object (the Bot) answers them.
import { Hub } from './hub.js';
import { Bot } from './discord/bot.js';
import { verifyDiscord } from './discord/verify.js';

export { Hub, Bot };

const LANDING_PAGE = `<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="theme-color" content="#070d1c"><title>Pawbis</title>
<style>html,body{margin:0;min-height:100%;background:#070d1c;color:#e6f0ff}body{min-height:100vh;display:grid;place-items:center;padding:24px 16px;text-align:center;font:16px/1.5 system-ui,-apple-system,"Segoe UI",Roboto,sans-serif}main{max-width:620px;width:100%}.logo{width:96px;height:96px;image-rendering:pixelated;border-radius:18px;object-fit:contain}h1{font-size:clamp(36px,8vw,56px);margin:14px 0 6px}p{color:#8fa6cc;margin:8px auto;max-width:600px}.actions{display:flex;justify-content:center;gap:10px;flex-wrap:wrap}a{display:inline-block;margin-top:18px;padding:12px 22px;border-radius:10px;color:#fff;text-decoration:none;font-weight:700;background:linear-gradient(180deg,#9a5cff,#6d35d6)}a.secondary{background:#111b31;border:1px solid #304263;color:#b8c8e6}.status{margin-top:26px;font-size:13px;color:#8fa6cc}</style>
</head><body><main><img class="logo" src="/pawbis-logo.svg" alt="Pawbis"><h1>Pawbis</h1><p>A fast, good-looking Minecraft client with cosmetics, friends and settings that follow you between PCs.</p><div class="actions"><a href="/download">Download Pawbis</a><a class="secondary" href="/admin/">Admin</a></div><div class="status">Pawbis server</div></main></body></html>`;

async function staticAsset(request, env, url) {
  if (url.pathname === '/' || url.pathname === '/index.html') return new Response(LANDING_PAGE, {headers:{'Content-Type':'text/html; charset=UTF-8','Cache-Control':'no-store'}});
  // Keep the important entry points in the Worker instead of letting the Assets handler turn them into 404s.
  // Cloudflare Assets does not reliably normalize /admin/ to /admin/index.html in every deployment mode.
  if (url.pathname === '/admin' || url.pathname === '/admin/') return Response.redirect(new URL('/admin/index.html', url), 302);
  if (url.pathname === '/download') return Response.redirect('https://github.com/RealFoxNight/pawbisclient/releases', 302);
  if (env.ASSETS) return env.ASSETS.fetch(request);
  if (url.pathname === '/pawbis-logo.svg') {
    try {
      const upstream = await fetch('https://raw.githubusercontent.com/RealFoxNight/pawbisclient/rebrand/pawbis-client/server/public/pawbis-logo.svg');
      if (upstream.status === 404) return new Response('Not found', {status:404});
      const headers = new Headers(upstream.headers);
      headers.set('Cache-Control','public, max-age=3600');
      headers.set('Content-Type','image/svg+xml; charset=UTF-8');
      headers.delete('Set-Cookie');
      return new Response(upstream.body,{status:upstream.status,headers});
    } catch { return new Response('Pawbis logo unavailable',{status:502}); }
  }
  if (url.pathname === '/pawbis-logo.png') return Response.redirect(new URL('/pawbis-logo.svg', url), 302);
  if (!/^\/(?:cosmetics|admin)(?:\/|$)/.test(url.pathname)) return new Response('Not found',{status:404});
  try {
    const upstream=await fetch('https://raw.githubusercontent.com/RealFoxNight/pawbisclient/rebrand/pawbis-client/server/public'+url.pathname);
    if(upstream.status===404)return new Response('Not found',{status:404});
    const headers=new Headers(upstream.headers); headers.set('Cache-Control','public, max-age=300'); headers.delete('Set-Cookie');
    return new Response(upstream.body,{status:upstream.status,headers});
  } catch { return new Response('Pawbis static asset unavailable',{status:502}); }
}

const bot = (env) => env.BOT.get(env.BOT.idFromName('pawbis-bot'));

async function discord(request, env, url) {
  if (request.method !== 'POST') return new Response('Pawbis Bot listens here for Discord.', { status: 405 });
  if (!env.DISCORD_PUBLIC_KEY || !env.BOT) return new Response('Pawbis Bot is not set up yet (deploy-server.bat --discord).', { status: 503 });
  const body = await verifyDiscord(request, env.DISCORD_PUBLIC_KEY);
  if (body === null) return new Response('Bad signature', { status: 401 });
  let i;
  try {
    i = JSON.parse(body);
  } catch {
    return new Response('Bad request', { status: 400 });
  }
  if (i.type === 1) return Response.json({ type: 1 }); // Discord checking the address works
  return bot(env).fetch(new Request('https://bot/interaction', { method: 'POST', body, headers: { 'X-Pawbis-Site': url.origin } }));
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname.startsWith('/v1/')) {
      const hub = env.HUB.get(env.HUB.idFromName('pawbis'));
      return hub.fetch(request);
    }
    if (url.pathname === '/discord/interactions') return discord(request, env, url);
    if (url.pathname.startsWith('/discord/admin/') && env.BOT) {
      const headers = new Headers(request.headers);
      headers.set('X-Pawbis-Site', url.origin);
      return bot(env).fetch(new Request(`https://bot${url.pathname}`, { method: request.method, headers, body: request.method === 'GET' ? undefined : await request.text() }));
    }
    return staticAsset(request, env, url);
  },
};
