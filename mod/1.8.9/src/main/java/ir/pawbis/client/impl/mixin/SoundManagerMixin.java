package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.Pawbis;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** XP Bottle Optimizer: fewer (or no) XP orb pickup sounds. */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
	@Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
	private void polar$xpSounds(SoundInstance sound, CallbackInfo ci) {
		if (Pawbis.modules() == null || sound == null) return;
		if (!Pawbis.modules().xpBottles.allowSound(String.valueOf(sound.getIdentifier()))) ci.cancel();
	}
}
