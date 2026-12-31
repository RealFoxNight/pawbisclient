package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.Pawbis;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Window title: "Pawbis Client 1.16.5" instead of "Minecraft* 1.16.5". And Multiplayer for offline accounts: since
 * June 2023 Microsoft's privileges check fails for them on 1.16.4/1.16.5, which greys out the Multiplayer button.
 */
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

	@Inject(method = "allowsMultiplayer", at = @At("RETURN"), cancellable = true, require = 0)
	private void polar$offlineMultiplayer(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) return;
		Minecraft mc = (Minecraft) (Object) this;
		if (mc.isDemo() || mc.getUser() == null) return;
		String name = mc.getUser().getName();
		java.util.UUID id = ir.pawbis.client.account.AccountSwitcher.parse(mc.getUser().getUuid());
		if (name != null && ir.pawbis.client.account.PawbisDirect.offlineUuid(name).equals(id)) cir.setReturnValue(true);
	}
}
