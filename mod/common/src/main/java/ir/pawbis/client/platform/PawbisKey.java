package ir.pawbis.client.platform;

/** Pawbis's own key binds, listed under "Pawbis Client" in Controls. */
public enum PawbisKey {
	MENU("menu"), HUD_EDITOR("hud_editor"), ZOOM("zoom"), FREELOOK("freelook"), COPY_COORDS("copy_coordinates"),
	ADD_WAYPOINT("add_waypoint"), WAYPOINTS("waypoints"), HITBOXES("hitboxes"), JOIN_INVITE("join_invite"),
	WORLD_MAP("world_map"), FRIENDS("friends"), PROFILE("profile"), OUTFITS("outfits"), TOGGLE_COSMETICS("toggle_cosmetics");

	public final String id;

	PawbisKey(String id) {
		this.id = id;
	}

	/** Translation key, e.g. key.pawbisclient.menu. */
	public String translationKey() {
		return "key.pawbisclient." + id;
	}
}
