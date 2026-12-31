package ir.pawbis.client.impl;

import ir.pawbis.client.platform.PawbisKey;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Map;

/** Pawbis Client key binds — all rebindable in Options > Controls under "Pawbis Client". */
public final class Keys {
	private static final String CATEGORY = "key.category.pawbisclient.main";
	private static final Map<PawbisKey, KeyMapping> KEYS = new EnumMap<PawbisKey, KeyMapping>(PawbisKey.class);

	private Keys() {
	}

	static void register() {
		add(PawbisKey.MENU, GLFW.GLFW_KEY_RIGHT_SHIFT);
		add(PawbisKey.HUD_EDITOR, GLFW.GLFW_KEY_UNKNOWN);
		add(PawbisKey.ZOOM, GLFW.GLFW_KEY_C);
		add(PawbisKey.FREELOOK, GLFW.GLFW_KEY_LEFT_ALT);
		add(PawbisKey.COPY_COORDS, GLFW.GLFW_KEY_J);
		add(PawbisKey.ADD_WAYPOINT, GLFW.GLFW_KEY_B);
		add(PawbisKey.WAYPOINTS, GLFW.GLFW_KEY_UNKNOWN);
		add(PawbisKey.HITBOXES, GLFW.GLFW_KEY_H);
		add(PawbisKey.JOIN_INVITE, GLFW.GLFW_KEY_Y);
		add(PawbisKey.WORLD_MAP, GLFW.GLFW_KEY_M);
		add(PawbisKey.FRIENDS, GLFW.GLFW_KEY_O);
		add(PawbisKey.PROFILE, GLFW.GLFW_KEY_P);
		add(PawbisKey.OUTFITS, GLFW.GLFW_KEY_G);
		add(PawbisKey.TOGGLE_COSMETICS, GLFW.GLFW_KEY_UNKNOWN);
	}

	private static void add(PawbisKey key, int defaultKey) {
		KEYS.put(key, KeyBindingHelper.registerKeyBinding(new KeyMapping(key.translationKey(), defaultKey, CATEGORY)));
	}

	public static KeyMapping get(PawbisKey key) {
		return KEYS.get(key);
	}
}
