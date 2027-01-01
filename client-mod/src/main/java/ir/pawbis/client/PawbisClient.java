package ir.pawbis.client;

import ir.pawbis.client.config.ConfigManager;
import ir.pawbis.client.gui.HudEditorScreen;
import ir.pawbis.client.gui.PawbisMenuScreen;
import ir.pawbis.client.hud.HudRenderer;
import ir.pawbis.client.module.Module;
import ir.pawbis.client.module.ModuleManager;
import ir.pawbis.client.util.CombatTracker;
import ir.pawbis.client.util.PawbisApi;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PawbisClient implements ClientModInitializer {
	public static final String MOD_ID = "pawbisclient";
	public static final Logger LOGGER = LoggerFactory.getLogger("Pawbis Client");

	private static ModuleManager modules;
	private static ConfigManager config;
	private static String version = "dev";

	@Override
	public void onInitializeClient() {
		version = FabricLoader.getInstance().getModContainer(MOD_ID)
			.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");

		modules = new ModuleManager();
		config = new ConfigManager(modules);
		config.load();

		PawbisKeys.register();
		HudRenderer.register();

		ClientTickEvents.END_CLIENT_TICK.register(PawbisClient::tick);
		ClientLifecycleEvents.CLIENT_STARTED.register(PawbisApi::start);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			config.save();
			PawbisApi.stop();
		});
		AttackEntityCallback.EVENT.register(CombatTracker::onAttack);
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> modules.autoGG.onGameMessage(message, overlay));

		LOGGER.info("Pawbis Client {} loaded with {} modules", version, modules.all().size());
	}

	private static void tick(Minecraft mc) {
		if (mc.player != null && mc.player.age % (20 * 60) == 0 && !PawbisApi.isAuthenticated()) {
			PawbisApi.reconnect(mc);
		}
		while (PawbisKeys.OPEN_MENU.consumeClick()) {
			if (mc.gui.screen() == null) mc.gui.setScreen(new PawbisMenuScreen(null));
		}
		while (PawbisKeys.HUD_EDITOR.consumeClick()) {
			if (mc.gui.screen() == null) mc.gui.setScreen(new HudEditorScreen(null));
		}
		CombatTracker.tick(mc);
		if (mc.world != null && mc.player != null && mc.player.age % (20 * 30) == 0) {
			PawbisApi.refreshOnline();
		}
		for (Module m : modules.all()) {
			try {
				m.tick(mc);
			} catch (RuntimeException e) {
				LOGGER.error("Module {} failed during tick; disabling it", m.id(), e);
				m.setEnabled(false);
			}
		}
	}

	public static ModuleManager modules() {
		return modules;
	}

	public static void saveConfig() {
		if (config != null) config.save();
	}

	public static String version() {
		return version;
	}
}
