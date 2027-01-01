package ir.pawbis.client.impl;

import com.mojang.blaze3d.platform.InputConstants;
import ir.pawbis.client.Pawbis;
import ir.pawbis.client.platform.PawbisKey;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

import java.util.EnumMap;
import java.util.Map;

/** Pawbis Client key binds - all rebindable in Options > Controls > Key Binds under "Pawbis Client". */
public final class Keys {
	private static final String CATEGORY = "key.categories." + Pawbis.MOD_ID;
	private static final Map<PawbisKey, KeyMapping> KEYS = new EnumMap<>(PawbisKey.class);

	private Keys() {
	}

	static void register() {
		add(PawbisKey.MENU, InputConstants.KEY_RSHIFT);
		add(PawbisKey.HUD_EDITOR, InputConstants.UNKNOWN.getValue());
		add(PawbisKey.ZOOM, InputConstants.KEY_C);
		add(PawbisKey.FREELOOK, InputConstants.KEY_LALT);
		add(PawbisKey.COPY_COORDS, InputConstants.KEY_J);
		add(PawbisKey.ADD_WAYPOINT, InputConstants.KEY_B);
		add(PawbisKey.WAYPOINTS, InputConstants.UNKNOWN.getValue());
		add(PawbisKey.HITBOXES, InputConstants.KEY_H);
		add(PawbisKey.JOIN_INVITE, InputConstants.KEY_Y);
		add(PawbisKey.WORLD_MAP, InputConstants.KEY_M);
		add(PawbisKey.FRIENDS, InputConstants.KEY_O);
		add(PawbisKey.PROFILE, InputConstants.KEY_P);
		add(PawbisKey.OUTFITS, InputConstants.KEY_G);
		add(PawbisKey.TOGGLE_COSMETICS, InputConstants.UNKNOWN.getValue());
	}

	private static void add(PawbisKey key, int defaultKey) {
		KEYS.put(key, KeyBindingHelper.registerKeyBinding(new KeyMapping(key.translationKey(), defaultKey, CATEGORY)));
	}

	public static KeyMapping get(PawbisKey key) {
		return KEYS.get(key);
	}
}
