package ir.pawbis.client.modules.chat;

import ir.pawbis.client.module.Category;
import ir.pawbis.client.module.Module;
import ir.pawbis.client.setting.ColorSetting;

/** Colour and opacity of the box behind chat. */
public class ChatBackgroundModule extends Module {
	public final ColorSetting color = add(new ColorSetting("color", "Background", 0x990B1426, true));

	public ChatBackgroundModule() {
		super("chat_background", "Chat Background", "Pick the colour and opacity of the box behind chat (0% for none).", Category.SOCIAL, false);
	}
}
