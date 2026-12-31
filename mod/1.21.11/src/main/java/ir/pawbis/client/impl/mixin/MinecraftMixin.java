package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.Pawbis;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Window title: "Pawbis Client 1.21.11" instead of "Minecraft* 1.21.11". */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "createTitle", at = @At("RETURN"), cancellable = true)
	private void polar$title(CallbackInfoReturnable<String> cir) {
		if (Pawbis.modules() == null || !Pawbis.modules().client.windowTitle.on()) return;
		String title = cir.getReturnValue();
		if (title.startsWith("Minecraft")) {
			cir.setReturnValue("Pawbis Client" + title.substring(title.startsWith("Minecraft*") ? 10 : 9));
		}
	}
}
