package ir.pawbis.client.modules.world;

import ir.pawbis.client.gui.WorldMapView;
import ir.pawbis.client.module.Category;
import ir.pawbis.client.module.Module;
import ir.pawbis.client.platform.PawbisKey;
import ir.pawbis.client.setting.BooleanSetting;

/** A map of everywhere you've been (press M), built from the chunks the game showed you. */
public class WorldMapModule extends Module {
	public final BooleanSetting showWaypoints = add(new BooleanSetting("show_waypoints", "Waypoints on the map", true));
	public final BooleanSetting grid = add(new BooleanSetting("grid", "Chunk grid", false));

	public WorldMapModule() {
		super("world_map", "World Map", "A map of everywhere you've been. Press M. Places you haven't seen stay dark.", Category.WORLD, true);
	}

	@Override
	public void tick() {
		while (p().consumePawbisKey(PawbisKey.WORLD_MAP)) {
			if (isEnabled() && p().inWorld() && !p().screenOpen()) p().open(new WorldMapView(null));
		}
	}
}
