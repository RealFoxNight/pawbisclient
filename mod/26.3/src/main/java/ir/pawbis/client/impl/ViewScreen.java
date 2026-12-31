package ir.pawbis.client.impl;

import com.mojang.blaze3d.platform.InputConstants;
import ir.pawbis.client.gui.KeyInput;
import ir.pawbis.client.gui.View;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Shows a Pawbis {@link View} as a 26.3 screen, forwarding drawing and input. */
public final class ViewScreen extends Screen {
	public final View view;

	public ViewScreen(View view) {
		super(Component.literal(view.title()));
		this.view = view;
	}

	@Override
	protected void init() {
		view.init(width, height);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
		view.renderBackground(McGfx.of(g), mouseX, mouseY);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
		ir.pawbis.client.gui.View.renderSafely(view, McGfx.of(g), mouseX, mouseY, a);
	}

	/** SDL buttons (1 left, 2 middle, 3 right) to Pawbis's (0 left, 1 right, 2 middle). */
	private static int button(int sdl) {
		switch (sdl) {
			case InputConstants.MOUSE_BUTTON_LEFT: return View.LEFT;
			case InputConstants.MOUSE_BUTTON_RIGHT: return View.RIGHT;
			case InputConstants.MOUSE_BUTTON_MIDDLE: return 2;
			default: return 10 + sdl;
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return ir.pawbis.client.gui.View.clickSafely(view, event.x(), event.y(), button(event.button()));
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		return view.mouseReleased(event.x(), event.y(), button(event.button()));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		return view.mouseDragged(event.x(), event.y(), button(event.button()), dx, dy);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		return view.mouseScrolled(x, y, scrollY);
	}

	public static KeyInput key(KeyEvent e) {
		KeyInput.Key k;
		int code = e.key();
		int shortcut = e.shortcutKey();
		if (e.isEscape()) k = KeyInput.Key.ESCAPE;
		else if (e.isConfirmation()) k = KeyInput.Key.ENTER;
		else if (code == InputConstants.KEY_BACKSPACE) k = KeyInput.Key.BACKSPACE;
		else if (code == InputConstants.KEY_DELETE) k = KeyInput.Key.DELETE;
		else if (e.isLeft()) k = KeyInput.Key.LEFT;
		else if (e.isRight()) k = KeyInput.Key.RIGHT;
		else if (e.isUp()) k = KeyInput.Key.UP;
		else if (e.isDown()) k = KeyInput.Key.DOWN;
		else if (code == InputConstants.KEY_HOME) k = KeyInput.Key.HOME;
		else if (code == InputConstants.KEY_END) k = KeyInput.Key.END;
		else if (code == InputConstants.KEY_TAB) k = KeyInput.Key.TAB;
		else if (code == InputConstants.KEY_F5) k = KeyInput.Key.F5;
		// letters by the character they type, so shortcuts follow the keyboard layout
		else if (shortcut == 'a') k = KeyInput.Key.A;
		else if (shortcut == 'c') k = KeyInput.Key.C;
		else if (shortcut == 'v') k = KeyInput.Key.V;
		else if (shortcut == 'x') k = KeyInput.Key.X;
		else if (shortcut == 'z') k = KeyInput.Key.Z;
		else if (shortcut == 'y') k = KeyInput.Key.Y;
		else if (shortcut == 'g') k = KeyInput.Key.G;
		else if (shortcut == 'f') k = KeyInput.Key.F;
		else k = KeyInput.Key.OTHER;
		return new KeyInput(k, e.hasShiftDown(), e.hasControlDownWithQuirk(), Keys.get(ir.pawbis.client.platform.PawbisKey.MENU).matches(e));
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (ir.pawbis.client.gui.View.keySafely(view, key(event))) return true;
		if (event.isEscape() && view.closeOnEscape()) {
			view.onClose();
			return true;
		}
		return false;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (!event.isAllowedChatCharacter()) return false;
		boolean used = false;
		for (char c : Character.toChars(event.codepoint())) used |= view.charTyped(c);
		return used;
	}

	@Override
	public void tick() {
		ir.pawbis.client.gui.View.tickSafely(view);
	}

	@Override
	public void removed() {
		view.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return view.pausesGame();
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return view.closeOnEscape();
	}

	@Override
	public void onClose() {
		view.onClose();
	}
}
