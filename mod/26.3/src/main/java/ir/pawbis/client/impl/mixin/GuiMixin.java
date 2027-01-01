package ir.pawbis.client.impl.mixin;

import ir.pawbis.client.Pawbis;
import ir.pawbis.client.gui.MultiplayerView;
import ir.pawbis.client.gui.PauseView;
import ir.pawbis.client.gui.TitleView;
import ir.pawbis.client.impl.ViewScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Swaps the vanilla title and multiplayer screens for Pawbis's (toggles in Pawbis Settings). */
@Mixin(Gui.class)
public abstract class GuiMixin {
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen polar$replaceScreen(Screen screen) {
		if (Pawbis.modules() == null) return screen;
		boolean menu = Pawbis.modules().client.customMainMenu.on();
		// closing a screen outside a world goes back to the title screen
		if (screen == null && menu && Minecraft.getInstance().level == null) return new ViewScreen(new TitleView());
		if (screen == null) return null;
		if (screen.getClass() == TitleScreen.class && menu) return new ViewScreen(new TitleView());
		if (screen.getClass() == PauseScreen.class && PauseView.replaces(screen)) return new ViewScreen(new PauseView());
		if (screen.getClass() == JoinMultiplayerScreen.class && Pawbis.modules().client.customServerList.on()) {
			return new ViewScreen(new MultiplayerView(((JoinMultiplayerScreenAccessor) screen).polar$lastScreen()));
		}
		return screen;
	}
}
