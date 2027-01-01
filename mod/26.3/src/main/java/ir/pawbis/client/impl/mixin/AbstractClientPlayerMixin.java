package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.impl.PawbisSkins;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pawbis skins on players: what the game asks for everywhere (the player model and its arm style, the hand in first
 * person). AvatarRendererMixin applies the texture too, in case this one doesn't apply.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true, require = 0)
	private void polar$skin(CallbackInfoReturnable<PlayerSkin> cir) {
		PlayerSkin s = cir.getReturnValue();
		PlayerSkin polar = PawbisSkins.apply(((AbstractClientPlayer) (Object) this).getUUID(), s);
		if (polar != s) cir.setReturnValue(polar);
	}
}
