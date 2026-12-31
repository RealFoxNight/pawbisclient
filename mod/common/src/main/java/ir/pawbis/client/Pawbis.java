package ir.pawbis.client;

import ir.pawbis.client.config.ConfigManager;
import ir.pawbis.client.gui.HudEditorView;
import ir.pawbis.client.gui.PawbisMenuView;
import ir.pawbis.client.module.Module;
import ir.pawbis.client.module.ModuleManager;
import ir.pawbis.client.platform.Platform;
import ir.pawbis.client.platform.PawbisKey;
import ir.pawbis.client.util.CombatTracker;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

/**
 * Pawbis Client's shared core: the module list, config and per-tick logic. Each Minecraft version's entrypoint calls
 * {@link #init} with its {@link Platform}, then {@link #tick} at the end of every client tick.
 */
public final class Pawbis {
	public static final String MOD_ID = "pawbisclient";

	private static ModuleManager modules;
	private static ConfigManager config;
	private static String version = "dev";

	private Pawbis() {
	}

	public static void init(Platform platform) {
		Platform.set(platform);
		ModContainer mod = FabricLoader.getInstance().getModContainer(MOD_ID).orElse(null);
		if (mod != null) version = mod.getMetadata().getVersion().getFriendlyString();
		modules = new ModuleManager();
		config = new ConfigManager(modules);
		config.load();
		Log.info("Pawbis Client " + version + " for Minecraft " + platform.minecraftVersion() + " loaded with " + modules.all().size() + " modules");
	}

	/** End of every client tick. */
	public static void tick() {
		Platform p = Platform.get();
		if (p == null || modules == null) return;
		while (p.consumePawbisKey(PawbisKey.MENU)) {
			if (!p.screenOpen()) p.open(new PawbisMenuView(null));
		}
		while (p.consumePawbisKey(PawbisKey.HUD_EDITOR)) {
			if (!p.screenOpen()) p.open(new HudEditorView(null));
		}
		CombatTracker.tick();
		// each part on its own, so one going wrong can't stop the others (or the game)
		safely("session stats", () -> ir.pawbis.client.world.SessionStats.tick(p));
		safely("last server", () -> ir.pawbis.client.world.LastServer.tick(p));
		safely("launch join", () -> ir.pawbis.client.world.LaunchJoin.tick(p));
		safely("chest sorting", () -> ir.pawbis.client.hooks.BoxSorter.tick(p));
		if (modules.worldMap.isEnabled()) safely("world map", () -> ir.pawbis.client.world.WorldMapStore.tick(p));
		safely("friends", ir.pawbis.client.social.PawbisSocial::tick);
		for (Module m : modules.all()) {
			try {
				m.tick();
			} catch (RuntimeException e) {
				Log.error("Module " + m.id() + " failed during tick; disabling it", e);
				m.setEnabled(false);
			}
		}
	}

	private static final java.util.Set<String> FAILED = new java.util.HashSet<String>();

	/** Runs one part of the client's tick; if it fails it is logged (once) instead of crashing the game. */
	private static void safely(String what, Runnable r) {
		try {
			r.run();
		} catch (RuntimeException e) {
			if (FAILED.add(what)) Log.error("Pawbis " + what + " failed", e);
		}
	}

	public static ModuleManager modules() {
		return modules;
	}

	public static ConfigManager config() {
		return config;
	}

	/** System/server messages (each version calls this from its chat hook). {@code overlay} = action bar. */
	public static void onGameMessage(String text, boolean overlay) {
		if (modules == null || text == null) return;
		if (!overlay && Platform.get() != null) ir.pawbis.client.world.SessionStats.onGameMessage(Platform.get(), text);
		for (Module m : modules.all()) {
			try {
				m.onGameMessage(text, overlay);
			} catch (RuntimeException e) {
				Log.error("Module " + m.id() + " failed handling a message", e);
			}
		}
	}

	/** Chat from other players (each version calls this from its chat hook). Text without formatting codes. */
	public static void onChatMessage(String text) {
		if (modules == null || text == null) return;
		for (Module m : modules.all()) {
			try {
				m.onChatMessage(text);
			} catch (RuntimeException e) {
				Log.error("Module " + m.id() + " failed handling chat", e);
			}
		}
	}

	public static void saveConfig() {
		if (config != null) config.save();
	}

	public static String version() {
		return version;
	}
}
