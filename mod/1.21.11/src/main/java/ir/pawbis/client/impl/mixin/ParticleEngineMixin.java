package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.Pawbis;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Particles: drops part of the new particles. */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void polar$fewerParticles(Particle particle, CallbackInfo ci) {
		if (Pawbis.modules() == null) return;
		if (Pawbis.modules().xpBottles.dropParticle() || Pawbis.modules().particles.isEnabled() && Pawbis.modules().particles.drop()) ci.cancel();
	}
}
