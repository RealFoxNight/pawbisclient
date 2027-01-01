package ir.pawbis.client.impl;

import ir.pawbis.client.cosmetics.Cosmetics;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** Pawbis skins: the skin a player saved to Pawbis, in place of the one the game has for them (see Cosmetics#skinTexture). */
public final class PawbisSkins {
	private PawbisSkins() {
	}

	public static PlayerSkin apply(UUID id, PlayerSkin s) {
		if (s == null) return null;
		Object tex = Cosmetics.skinTexture(id, s.texture() == null ? null : s.texture().toString());
		if (!(tex instanceof ResourceLocation t) || t.equals(s.texture())) return s;
		return new PlayerSkin(t, null, s.capeTexture(), s.elytraTexture(), Cosmetics.skinSlim(id) ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE, s.secure());
	}
}
