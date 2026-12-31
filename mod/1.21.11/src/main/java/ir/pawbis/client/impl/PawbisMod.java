package ir.pawbis.client.impl;

import ir.pawbis.client.Pawbis;
import ir.pawbis.client.hud.HudRenderer;
import ir.pawbis.client.modules.inventory.ItemDurabilityModule;
import ir.pawbis.client.platform.ItemView;
import ir.pawbis.client.util.CombatTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.BooleanSupplier;

/** Minecraft 1.21.11 entrypoint: hands the shared core a {@link McPlatform} and wires it into the game's events. */
public class PawbisMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Pawbis.init(new McPlatform());
		Keys.register();
		registerHud();
		PayloadTypeRegistry.playC2S().register(PawbisPresencePayload.TYPE, PawbisPresencePayload.CODEC);

		ClientTickEvents.END_CLIENT_TICK.register(mc -> Pawbis.tick());
		ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Pawbis.saveConfig());
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> Pawbis.onGameMessage(message.getString(), overlay));
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			if (Pawbis.modules() == null || stack.isEmpty()) return;
			ItemView view = McPlatform.view(stack);
			String line = Pawbis.modules().itemDurability.line(view, flag.isAdvanced());
			if (line != null) lines.add(Component.literal(line).withColor(ItemDurabilityModule.color(view)));
		});
		ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> Pawbis.onChatMessage(message.getString()));
		// fires on both client and integrated server, so only count your own hits
		AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
			if (player == Minecraft.getInstance().player && target instanceof LivingEntity) {
				CombatTracker.onHit(Math.sqrt(target.getBoundingBox().distanceToSqr(player.getEyePosition())));
			}
			return InteractionResult.PASS;
		});
	}

	private static void registerHud() {
		// Pawbis's layer sits just under chat, so chat and the tab list still draw on top of mods.
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(Pawbis.MOD_ID, "hud"),
			(g, dt) -> HudRenderer.render(McGfx.of(g)));
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, dt) -> {
			if (!HudRenderer.drawCrosshair(McGfx.of(g))) original.render(g, dt);
		});
		hideWhen(VanillaHudElements.STATUS_EFFECTS, HudRenderer::hideVanillaEffects);
		hideWhen(VanillaHudElements.SCOREBOARD, HudRenderer::hideScoreboard);
		hideWhen(VanillaHudElements.BOSS_BAR, HudRenderer::hideBossBar);
		hideWhen(VanillaHudElements.MISC_OVERLAYS, HudRenderer::hideOverlays);
		// Pawbis's Tab List takes the vanilla player list's place (above chat)
		HudElementRegistry.replaceElement(VanillaHudElements.PLAYER_LIST, original -> (HudElement) (g, dt) -> {
			if (HudRenderer.hideTabList()) HudRenderer.renderTabList(McGfx.of(g));
			else original.render(g, dt);
		});
	}

	private static void hideWhen(Identifier layer, BooleanSupplier hidden) {
		HudElementRegistry.replaceElement(layer, original -> (HudElement) (g, dt) -> {
			if (!hidden.getAsBoolean()) original.render(g, dt);
		});
	}
}
