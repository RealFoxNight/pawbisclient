package ir.pawbis.client.hud;

import ir.pawbis.client.Pawbis;
import ir.pawbis.client.gfx.Gfx;
import ir.pawbis.client.gui.HudEditorView;
import ir.pawbis.client.module.HudModule;
import ir.pawbis.client.module.ModuleManager;
import ir.pawbis.client.modules.HudTweaksModule;
import ir.pawbis.client.platform.Platform;
import ir.pawbis.client.module.Module;
import ir.pawbis.client.util.ClickTracker;
import ir.pawbis.client.util.FrameStats;
import ir.pawbis.client.util.Popups;

/**
 * Draws Pawbis's HUD mods. Each version calls {@link #render} from its HUD hook (just under chat), and asks the
 * {@code hide*} methods before drawing the vanilla pieces Pawbis can replace or hide.
 */
public final class HudRenderer {
	private HudRenderer() {
	}

	public static void render(Gfx g) {
		ClickTracker.update();
		FrameStats.frame();
		ModuleManager modules = Pawbis.modules();
		Platform p = Platform.get();
		if (modules == null || p == null) return;
		if (p.currentView() instanceof HudEditorView) return; // the editor draws previews itself
		if (modules.client.hideHudInDebug.on() && p.debugScreenOpen()) return;

		if (modules.lowHealth.isEnabled()) modules.lowHealth.render(g);
		int w = g.width(), h = g.height();
		for (HudModule module : modules.hud()) {
			if (module == modules.tabList) continue; // drawn where the game draws its player list
			if (module.isEnabled() && module.unavailableReason() == null) {
				try {
					module.render(g, w, h, false);
				} catch (RuntimeException e) {
					failed(module, e);
				}
			}
		}
		for (Module module : modules.all()) {
			if (!module.isEnabled() || module instanceof HudModule) continue;
			try {
				module.renderOverlay(g);
			} catch (RuntimeException e) {
				failed(module, e);
			}
		}
		Popups.render(g);
	}

	/** A HUD mod that broke while drawing: switched off with a note, instead of crashing the game. */
	private static void failed(Module module, RuntimeException e) {
		ir.pawbis.client.Log.error("HUD mod " + module.id() + " failed while drawing; switching it off", e);
		module.setEnabled(false);
		Popups.show(module.name() + " hit a problem and was switched off", 0xFFFF6B6B, 4000);
	}

	/** Pawbis's Tab List, drawn in place of the game's player list (each version calls this from that spot). */
	public static void renderTabList(Gfx g) {
		ModuleManager m = Pawbis.modules();
		if (m == null || Platform.get() == null || !m.tabList.isEnabled()) return;
		if (m.client.hideHudInDebug.on() && Platform.get().debugScreenOpen()) return;
		m.tabList.render(g, g.width(), g.height(), false);
	}

	/** Draws Pawbis's crosshair instead of the vanilla one when it returns true. */
	public static boolean drawCrosshair(Gfx g) {
		ModuleManager m = Pawbis.modules();
		if (m == null || !m.crosshair.shouldDraw()) return false;
		m.crosshair.draw(g);
		return true;
	}

	private static HudTweaksModule tweaks() {
		return Pawbis.modules() == null ? null : Pawbis.modules().hudTweaks;
	}

	public static boolean hideVanillaEffects() {
		HudTweaksModule t = tweaks();
		return t != null && t.hides(t.hideVanillaEffects) && Pawbis.modules().byId("potion_effects").isEnabled();
	}

	/** The game's sidebar is hidden (HUD Tweaks) or drawn by Pawbis's Scoreboard mod instead. */
	public static boolean hideScoreboard() {
		HudTweaksModule t = tweaks();
		if (t == null) return false;
		return t.hides(t.hideScoreboard) || Pawbis.modules().scoreboard.isEnabled();
	}

	public static boolean hideBossBar() {
		HudTweaksModule t = tweaks();
		if (t == null) return false;
		return t.hides(t.hideBossBar) || Pawbis.modules().bossBar.isEnabled();
	}

	/** Pawbis's Tab List mod draws the player list instead of the game. */
	public static boolean hideTabList() {
		ModuleManager m = Pawbis.modules();
		return m != null && m.tabList.isEnabled();
	}

	public static boolean hideOverlays() {
		HudTweaksModule t = tweaks();
		return t != null && t.hides(t.noOverlays);
	}
}
