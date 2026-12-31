package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.impl.PawbisCosmeticsFeature;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pawbis cosmetics on players: the model layer. */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
	@Inject(method = "<init>(Lnet/minecraft/client/render/entity/EntityRenderDispatcher;Z)V", at = @At("TAIL"))
	private void polar$addFeature(EntityRenderDispatcher dispatcher, boolean slim, CallbackInfo ci) {
		((LivingEntityRendererInvoker) this).polar$addFeature(new PawbisCosmeticsFeature((PlayerEntityRenderer) (Object) this));
	}
}
