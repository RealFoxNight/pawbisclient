package ir.pawbis.client.modules.hud;

import ir.pawbis.client.module.Category;
import ir.pawbis.client.module.TextHudModule;
import ir.pawbis.client.setting.ModeSetting;
import ir.pawbis.client.util.ClickTracker;

import java.util.List;

public class CpsModule extends TextHudModule {
	private final ModeSetting mode = add(new ModeSetting("mode", "Show", "Left + Right", "Left + Right", "Left only"));

	public CpsModule() {
		super("cps", "CPS", "Clicks per second for left and right click.", Category.COMBAT, true, 4, 42);
	}

	@Override
	protected List<String> lines(boolean preview) {
		int l = ClickTracker.leftCps(), r = ClickTracker.rightCps();
		return List.of(mode.is("Left only") ? l + " CPS" : l + " | " + r + " CPS");
	}
}
