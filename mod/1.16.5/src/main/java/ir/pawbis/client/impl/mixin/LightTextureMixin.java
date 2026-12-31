package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.Pawbis;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Fullbright: the lightmap is built as if brightness were far past "Bright", without touching your option. */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
	@Redirect(method = "updateLightTexture", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;gamma:D", opcode = 180))
	private double polar$gamma(Options options) {
		return Pawbis.modules() != null && Pawbis.modules().fullbright.isEnabled() ? 16.0 : options.gamma;
	}
}
