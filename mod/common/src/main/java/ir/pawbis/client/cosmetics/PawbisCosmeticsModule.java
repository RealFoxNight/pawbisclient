package ir.pawbis.client.cosmetics;

import ir.pawbis.client.module.Category;
import ir.pawbis.client.module.Module;
import ir.pawbis.client.setting.BooleanSetting;
import ir.pawbis.client.setting.NumberSetting;

/**
 * Pawbis cosmetics in game: capes, wings, hats, back items and auras that Pawbis players picked in the launcher's
 * wardrobe, and the Pawbis badge next to their names. Only other Pawbis players see them.
 */
public class PawbisCosmeticsModule extends Module {
	private final BooleanSetting others = add(new BooleanSetting("show_others", "Show other players' cosmetics", true));
	/** Shown / Hidden in fights / Hidden. "Hidden in fights" starts at the first hit given or taken and ends 10 s after. */
	public final ir.pawbis.client.setting.ModeSetting othersMode = add(new ir.pawbis.client.setting.ModeSetting("others_mode", "Other players' cosmetics",
			"Shown", "Shown", "Hidden in fights", "Hidden"));
	private long lastHurt;
	private final BooleanSetting own = add(new BooleanSetting("show_own", "Show my cosmetics", true));
	private final BooleanSetting auras = add(new BooleanSetting("auras", "Show auras", true));
	private final BooleanSetting companions = add(new BooleanSetting("companions", "Show companions", true));
	private final BooleanSetting badges = add(new BooleanSetting("badges", "Show the Pawbis badge next to names", true));
	private final BooleanSetting animateWings = add(new BooleanSetting("animate_wings", "Animate wings", true));
	private final BooleanSetting wingParticles = add(new BooleanSetting("wing_particles", "Wing particles", true));
	private final NumberSetting wingSize = add(new NumberSetting("wing_size", "Wing size", 100, 80, 120, 5, "%"));

	public PawbisCosmeticsModule() {
		super("pawbis_cosmetics", "Pawbis Cosmetics", "Capes, wings, hats and auras from the Pawbis wardrobe.", Category.CUSTOMIZATION, true);
	}

	boolean showOthers() {
		return others.on();
	}

	/** Whether other players' cosmetics are drawn right now (the old on/off switch still counts as Hidden). */
	boolean showOthersNow() {
		if (!others.on()) return false;
		String m = othersMode.get();
		if ("Hidden".equals(m)) return false;
		if ("Hidden in fights".equals(m)) {
			long since = Math.min(ir.pawbis.client.util.CombatTracker.msSinceLastHit(), System.currentTimeMillis() - lastHurt);
			return since > 10_000;
		}
		return true;
	}

	/** The Controls key: Shown, Hidden in fights, Hidden, round again. */
	public void cycleOthers() {
		String[] modes = {"Shown", "Hidden in fights", "Hidden"};
		String m = othersMode.get();
		int i = 0;
		for (int k = 0; k < modes.length; k++) if (modes[k].equals(m)) i = k;
		othersMode.set(modes[(i + 1) % modes.length]);
		if (!others.on()) others.toggle();
		ir.pawbis.client.Pawbis.saveConfig();
		ir.pawbis.client.util.Popups.show("Other players' cosmetics: " + othersMode.get(), 0xFF5AD8FF, 2000);
	}

	boolean showOwn() {
		return own.on();
	}

	boolean showAuras() {
		return auras.on();
	}

	boolean showCompanions() {
		return companions.on();
	}

	boolean showBadges() {
		return badges.on();
	}

	/** Off: wings hold their resting pose (their glow and colours still move). */
	boolean animateWings() {
		return animateWings.on();
	}

	boolean wingParticles() {
		return wingParticles.on();
	}

	/** How big wings are drawn, 0.8 .. 1.2. */
	float wingScale() {
		return (float) (wingSize.get() / 100.0);
	}

	@Override
	public void tick() {
		if (p().hasPlayer() && p().damageTilt() > 0) lastHurt = System.currentTimeMillis();
		while (p().consumePawbisKey(ir.pawbis.client.platform.PawbisKey.TOGGLE_COSMETICS)) cycleOthers();
		while (p().consumePawbisKey(ir.pawbis.client.platform.PawbisKey.OUTFITS)) {
			if (isEnabled() && p().inWorld() && !p().screenOpen() && ir.pawbis.client.account.LauncherBridge.available()) p().open(new ir.pawbis.client.gui.OutfitWheelView(null));
		}
		Cosmetics.tick();
	}
}
