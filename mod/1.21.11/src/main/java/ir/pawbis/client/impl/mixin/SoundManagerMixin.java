package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.Pawbis;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** XP Bottle Optimizer: fewer (or no) XP orb pickup sounds. */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
	@Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;", at = @At("HEAD"), cancellable = true)
	private void polar$xpSounds(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (Pawbis.modules() == null || sound == null) return;
		if (!Pawbis.modules().xpBottles.allowSound(String.valueOf(sound.getIdentifier()))) cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
	}
}
