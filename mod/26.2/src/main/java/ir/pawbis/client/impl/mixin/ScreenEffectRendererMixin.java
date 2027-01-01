package ir.pawbis.client.impl.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import ir.pawbis.client.Pawbis;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Fire: the burning overlay drawn lower on the screen. */
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
	@Inject(method = "submitFire", at = @At("HEAD"))
	private static void polar$lowerFire(PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
		poseStack.pushPose();
		if (Pawbis.modules() != null && Pawbis.modules().lowFire.isEnabled()) poseStack.translate(0f, -Pawbis.modules().lowFire.offset(), 0f);
	}

	@Inject(method = "submitFire", at = @At("RETURN"))
	private static void polar$lowerFireEnd(PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
		poseStack.popPose();
	}
}
