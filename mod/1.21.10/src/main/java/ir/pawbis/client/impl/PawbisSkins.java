package ir.pawbis.client.impl;

import ir.pawbis.client.cosmetics.Cosmetics;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.UUID;

/** Pawbis skins: the skin a player saved to Pawbis, in place of the one the game has for them (see Cosmetics#skinTexture). */
public final class PawbisSkins {
	private PawbisSkins() {
	}

	public static PlayerSkin apply(UUID id, PlayerSkin s) {
		if (s == null) return null;
		ClientAsset.Texture body = s.body();
		Object tex = Cosmetics.skinTexture(id, body == null ? null : String.valueOf(body.texturePath()));
		if (!(tex instanceof ResourceLocation t)) return s;
		if (body != null && t.equals(body.texturePath())) return s; // already on
		ClientAsset.Texture skin = new ClientAsset.ResourceTexture(t, t);
		return new PlayerSkin(skin, s.cape(), s.elytra(), model(s.model(), Cosmetics.skinSlim(id)), s.secure());
	}

	/** The arm style, as the game's own enum (SLIM or WIDE). */
	private static <E extends Enum<E>> E model(E like, boolean slim) {
		return Enum.valueOf(like.getDeclaringClass(), slim ? "SLIM" : "WIDE");
	}
}
