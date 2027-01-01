package ir.pawbis.client.mixin;

import ir.pawbis.client.PawbisClient;
import ir.pawbis.client.gui.PawbisMultiplayerScreen;
import ir.pawbis.client.gui.PawbisTitleScreen;
import net.minecraft.client.gui.Gui;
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
	private Screen polar$mainMenu(Screen screen) {
		if (screen != null && screen.getClass() == TitleScreen.class
			&& PawbisClient.modules() != null && PawbisClient.modules().client.customMainMenu.on()) {
			return new PawbisTitleScreen();
		}
		if (screen != null && screen.getClass() == JoinMultiplayerScreen.class
			&& PawbisClient.modules() != null && PawbisClient.modules().client.customServerList.on()) {
			return new PawbisMultiplayerScreen(((JoinMultiplayerScreenAccessor) screen).polar$lastScreen());
		}
		return screen;
	}
}
