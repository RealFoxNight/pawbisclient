package ir.pawbis.client.impl;

import ir.pawbis.client.Pawbis;
import net.fabricmc.api.ClientModInitializer;

/**
 * Minecraft 1.8.9 (Legacy Fabric) entrypoint: hands the shared core a {@link McPlatform}. 1.8.9 has no Fabric events,
 * so ticks, the HUD, chat, hits and key binds all come from mixins.
 */
public class PawbisMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Pawbis.init(new McPlatform());
	}
}
