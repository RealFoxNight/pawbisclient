package ir.pawbis.client.modules;

import ir.pawbis.client.module.Category;
import ir.pawbis.client.module.Module;

/** HUD mods drawn in Pawbis's smooth font. */
public class CustomFontModule extends Module {
	public CustomFontModule() {
		super("custom_font", "Custom Font", "Smooth font for your HUD mods.", Category.CUSTOMIZATION, false);
	}
}
