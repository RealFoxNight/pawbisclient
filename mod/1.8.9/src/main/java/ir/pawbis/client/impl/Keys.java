package ir.pawbis.client.impl;

import ir.pawbis.client.platform.PawbisKey;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.input.Keyboard;

import java.util.EnumMap;
import java.util.Map;

/**
 * Pawbis Client key binds — all rebindable in Options > Controls under "Pawbis Client". 1.8.9 has no key bind API, so
 * GameOptionsMixin adds these to the options' key list before options.txt is read.
 */
public final class Keys {
	private static final String CATEGORY = "key.category.pawbisclient.main";
	private static final Map<PawbisKey, KeyBinding> KEYS = new EnumMap<PawbisKey, KeyBinding>(PawbisKey.class);

	static {
		add(PawbisKey.MENU, Keyboard.KEY_RSHIFT);
		add(PawbisKey.HUD_EDITOR, Keyboard.KEY_NONE);
		add(PawbisKey.ZOOM, Keyboard.KEY_C);
		add(PawbisKey.FREELOOK, Keyboard.KEY_LMENU);
		add(PawbisKey.COPY_COORDS, Keyboard.KEY_J);
		add(PawbisKey.ADD_WAYPOINT, Keyboard.KEY_B);
		add(PawbisKey.WAYPOINTS, Keyboard.KEY_NONE);
		add(PawbisKey.HITBOXES, Keyboard.KEY_H);
		add(PawbisKey.JOIN_INVITE, Keyboard.KEY_Y);
		add(PawbisKey.WORLD_MAP, Keyboard.KEY_M);
		add(PawbisKey.FRIENDS, Keyboard.KEY_O);
		add(PawbisKey.PROFILE, Keyboard.KEY_P);
		add(PawbisKey.OUTFITS, Keyboard.KEY_G);
		add(PawbisKey.TOGGLE_COSMETICS, Keyboard.KEY_NONE);
	}

	private Keys() {
	}

	private static void add(PawbisKey key, int defaultKey) {
		KEYS.put(key, new KeyBinding(key.translationKey(), defaultKey, CATEGORY));
	}

	public static KeyBinding get(PawbisKey key) {
		return KEYS.get(key);
	}

	public static KeyBinding[] all() {
		return KEYS.values().toArray(new KeyBinding[0]);
	}
}
