package ir.pawbis.client.impl;

import com.mojang.blaze3d.platform.InputConstants;
import ir.pawbis.client.Pawbis;
import ir.pawbis.client.platform.PawbisKey;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

/** Pawbis Client key binds — all rebindable in Options > Controls > Key Binds under "Pawbis Client". */
public final class Keys {
	private static final Map<PawbisKey, KeyMapping> KEYS = new EnumMap<>(PawbisKey.class);

	private Keys() {
	}

	static void register() {
		KeyMapping.Category category = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(Pawbis.MOD_ID, "main"));
		add(PawbisKey.MENU, InputConstants.KEY_RSHIFT, category);
		add(PawbisKey.HUD_EDITOR, InputConstants.UNKNOWN.getValue(), category);
		add(PawbisKey.ZOOM, InputConstants.KEY_C, category);
		add(PawbisKey.FREELOOK, InputConstants.KEY_LALT, category);
		add(PawbisKey.COPY_COORDS, InputConstants.KEY_J, category);
		add(PawbisKey.ADD_WAYPOINT, InputConstants.KEY_B, category);
		add(PawbisKey.WAYPOINTS, InputConstants.UNKNOWN.getValue(), category);
		add(PawbisKey.HITBOXES, InputConstants.KEY_H, category);
		add(PawbisKey.JOIN_INVITE, InputConstants.KEY_Y, category);
		add(PawbisKey.WORLD_MAP, InputConstants.KEY_M, category);
		add(PawbisKey.FRIENDS, InputConstants.KEY_O, category);
		add(PawbisKey.PROFILE, InputConstants.KEY_P, category);
		add(PawbisKey.OUTFITS, InputConstants.KEY_G, category);
		add(PawbisKey.TOGGLE_COSMETICS, InputConstants.UNKNOWN.getValue(), category);
	}

	private static void add(PawbisKey key, int defaultKey, KeyMapping.Category category) {
		KEYS.put(key, KeyBindingHelper.registerKeyBinding(new KeyMapping(key.translationKey(), defaultKey, category)));
	}

	public static KeyMapping get(PawbisKey key) {
		return KEYS.get(key);
	}
}
