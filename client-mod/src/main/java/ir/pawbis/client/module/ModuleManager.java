package ir.pawbis.client.module;

import ir.pawbis.client.modules.AutoGGModule;
import ir.pawbis.client.modules.ClientSettingsModule;
import ir.pawbis.client.modules.CustomCrosshairModule;
import ir.pawbis.client.modules.FreelookModule;
import ir.pawbis.client.modules.FullbrightModule;
import ir.pawbis.client.modules.HudTweaksModule;
import ir.pawbis.client.modules.NoHurtCamModule;
import ir.pawbis.client.modules.ZoomModule;
import ir.pawbis.client.modules.hud.ArmorStatusModule;
import ir.pawbis.client.modules.hud.ClockModule;
import ir.pawbis.client.modules.hud.ComboCounterModule;
import ir.pawbis.client.modules.hud.CompassModule;
import ir.pawbis.client.modules.hud.CoordinatesModule;
import ir.pawbis.client.modules.hud.CpsModule;
import ir.pawbis.client.modules.hud.FpsModule;
import ir.pawbis.client.modules.hud.ItemCounterModule;
import ir.pawbis.client.modules.hud.KeystrokesModule;
import ir.pawbis.client.modules.hud.LowHealthWarningModule;
import ir.pawbis.client.modules.hud.MemoryModule;
import ir.pawbis.client.modules.hud.PingModule;
import ir.pawbis.client.modules.hud.PotionEffectsModule;
import ir.pawbis.client.modules.hud.ReachDisplayModule;
import ir.pawbis.client.modules.hud.ServerAddressModule;
import ir.pawbis.client.modules.hud.SessionTimeModule;
import ir.pawbis.client.modules.hud.SpeedModule;
import ir.pawbis.client.modules.hud.ToggleSprintModule;
import ir.pawbis.client.modules.hud.WatermarkModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds every module. Frequently used ones have direct fields for the mixins and renderer. */
public final class ModuleManager {
	private final List<Module> modules = new ArrayList<>();
	private final List<HudModule> hud = new ArrayList<>();

	public final ClientSettingsModule client = add(new ClientSettingsModule());
	public final ZoomModule zoom = add(new ZoomModule());
	public final FreelookModule freelook = add(new FreelookModule());
	public final FullbrightModule fullbright = add(new FullbrightModule());
	public final CustomCrosshairModule crosshair = add(new CustomCrosshairModule());
	public final HudTweaksModule hudTweaks = add(new HudTweaksModule());
	public final AutoGGModule autoGG = add(new AutoGGModule());
	public final LowHealthWarningModule lowHealth = add(new LowHealthWarningModule());

	public ModuleManager() {
		add(new NoHurtCamModule());
		add(new WatermarkModule());
		add(new FpsModule());
		add(new CpsModule());
		add(new PingModule());
		add(new KeystrokesModule());
		add(new ArmorStatusModule());
		add(new PotionEffectsModule());
		add(new ToggleSprintModule());
		add(new CoordinatesModule());
		add(new CompassModule());
		add(new ClockModule());
		add(new ServerAddressModule());
		add(new SpeedModule());
		add(new ReachDisplayModule());
		add(new ComboCounterModule());
		add(new ItemCounterModule());
		add(new SessionTimeModule());
		add(new MemoryModule());
	}

	private <M extends Module> M add(M module) {
		modules.add(module);
		if (module instanceof HudModule h) hud.add(h);
		return module;
	}

	public List<Module> all() {
		return Collections.unmodifiableList(modules);
	}

	public List<HudModule> hud() {
		return Collections.unmodifiableList(hud);
	}

	public Module byId(String id) {
		for (Module m : modules) if (m.id().equals(id)) return m;
		return null;
	}
}
