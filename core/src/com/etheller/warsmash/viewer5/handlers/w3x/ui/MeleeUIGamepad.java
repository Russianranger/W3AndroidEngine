package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.etheller.warsmash.input.gamepad.GamepadButton;
import com.etheller.warsmash.input.gamepad.GamepadFaces;
import com.etheller.warsmash.input.gamepad.GamepadInput;
import com.etheller.warsmash.input.gamepad.GamepadLayer;
import com.etheller.warsmash.input.gamepad.GamepadTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/**
 * What a gamepad does in the game beyond keys and clicks, and the marks that tell which of its buttons presses what
 * while a shoulder button is held. Everything but the drawing and the camera is asked while the simulation is held.
 */
final class MeleeUIGamepad implements GamepadTarget, Disposable {
	private static final Color GOLD = new Color(1.0f, 0.83f, 0.07f, 1.0f);
	/** A mark's size beside the command button, the item or the group it stands on. */
	private static final float CARD_MARK = 0.46f;
	private static final float ITEM_MARK = 0.54f;
	private static final float GROUP_MARK = 0.6f;
	/** The dark face of a mark within its gold rim, and the arrow within that. */
	private static final float FACE = 0.88f;
	private static final float ARROW = 0.8f;
	private static final int CELL = 64;

	private final MeleeUI ui;
	private final float[] bounds = new float[4];
	private final Rectangle row = new Rectangle();
	private final GlyphLayout glyphs = new GlyphLayout();
	/** A disc, an arrow to the left and one upwards, side by side. */
	private Texture shapes;
	private BitmapFont font;

	MeleeUIGamepad(final MeleeUI ui) {
		this.ui = ui;
	}

	// ---- what the pad asks for

	private static boolean isPressable(final CommandCardIcon icon) {
		return icon.isVisible() && ((icon.getOrderId() != 0) || icon.isMenuButton());
	}

	private static void press(final CommandCardIcon icon) {
		icon.onClick(Input.Buttons.LEFT);
	}

	private void playClick() {
		this.ui.war3MapViewer.getUiSounds().getSound("InterfaceClick").play(this.ui.uiScene.audioContext, 0, 0, 0);
	}

	private CommandCardIcon buttonOfOrder(final int orderId) {
		for (final CommandCardIcon[] icons : this.ui.commandCard) {
			for (final CommandCardIcon icon : icons) {
				if (icon.isUsable() && !icon.isMenuButton() && (icon.getOrderId() == orderId)) {
					return icon;
				}
			}
		}
		return null;
	}

	@Override
	public void pressCommandCard(final int index) {
		this.ui.input.flushScriptSelection();
		if (!this.ui.takesGamepadCommands()) {
			return;
		}
		final CommandCardIcon icon = this.ui.commandCard[index / MeleeUI.COMMAND_CARD_WIDTH][index
				% MeleeUI.COMMAND_CARD_WIDTH];
		if (isPressable(icon)) {
			press(icon);
			playClick();
		}
	}

	@Override
	public void pressOrder(final int orderId) {
		this.ui.input.flushScriptSelection();
		final CommandCardIcon icon = this.ui.takesGamepadCommands() ? buttonOfOrder(orderId) : null;
		if (icon != null) {
			press(icon);
			playClick();
		}
	}

	@Override
	public boolean attackMove(final int screenX, final int screenY) {
		this.ui.input.flushScriptSelection();
		if (!this.ui.takesGamepadCommands() || (this.ui.activeCommand != null) || (this.ui.draggingItem != null)
				|| this.ui.minimapSignalTargeting) {
			return false;
		}
		final boolean minimap = this.ui.input.isOverMinimap(screenX, screenY);
		final boolean covered = !minimap && this.ui.input.isOverInterface(screenX, screenY);
		if (covered && (this.ui.input.isOverClickableUi(screenX, screenY)
				|| (this.ui.touchOverlaySlotAt(screenX, screenY) >= 0))) {
			return false;
		}
		final CommandCardIcon attack = buttonOfOrder(OrderIds.attack);
		if (attack == null) {
			return false;
		}
		if (covered) {
			// Nothing of the world is under the pointer: the command waits for a click, as with its key.
			press(attack);
			playClick();
			return true;
		}
		final boolean ground = !minimap && !this.ui.input.isAttackTargetAt(screenX, screenY);
		press(attack);
		if (this.ui.activeCommand != null) {
			this.ui.input.useActiveCommandAt(screenX, screenY, ground);
		}
		return true;
	}

	@Override
	public boolean isSelectingAt(final int screenX, final int screenY) {
		return this.ui.takesGamepadCommands() && (this.ui.activeCommand == null) && (this.ui.draggingItem == null)
				&& !this.ui.minimapSignalTargeting && !this.ui.input.isOverInterface(screenX, screenY);
	}

	@Override
	public void selectGroup(final int slot) {
		if (this.ui.takesGamepadCommands()) {
			this.ui.groups.selectControlGroupSlot(slot);
		}
	}

	@Override
	public void assignGroup(final int slot) {
		if (this.ui.takesGamepadCommands() && this.ui.input.hasOrderableSelection()) {
			this.ui.groups.assignControlGroupSlot(slot, false);
		}
	}

	@Override
	public boolean scrollCamera(final float right, final float up) {
		if (!this.ui.touchScrollBounds(this.bounds)) {
			return false;
		}
		this.ui.touchScroll(right, up);
		return true;
	}

	@Override
	public void pressMenu() {
		this.ui.keyDown(Input.Keys.BACK);
		this.ui.keyUp(Input.Keys.BACK);
	}

	@Override
	public boolean cancel() {
		if (this.ui.smashEscMenu.isVisible() || this.ui.chat.isEntryOpen()) {
			return false;
		}
		if (this.ui.draggingItem != null) {
			this.ui.commands.cancelCarriedItem();
			return true;
		}
		if (this.ui.questDialog.isVisible()) {
			this.ui.questDialog.setVisible(false);
			return true;
		}
		return false;
	}

	// ---- the marks

	/**
	 * @param card whether the command card and the items are where their buttons are; the Hero Arena console shows them
	 *             in a look of its own
	 */
	void render(final SpriteBatch batch, final boolean card) {
		final GamepadLayer layer = GamepadInput.labelledLayer();
		if ((layer == GamepadLayer.NONE) || !this.ui.takesGamepadCommands()) {
			return;
		}
		load();
		final GamepadFaces faces = GamepadInput.installedFaces();
		if (layer == GamepadLayer.GROUPS) {
			renderGroups(batch, layer, faces);
		}
		else if (card) {
			renderCard(batch, layer, faces);
			renderItems(batch, layer);
		}
		batch.setColor(Color.WHITE);
	}

	private void renderCard(final SpriteBatch batch, final GamepadLayer layer, final GamepadFaces faces) {
		for (int i = 0; i < (MeleeUI.COMMAND_CARD_HEIGHT * MeleeUI.COMMAND_CARD_WIDTH); i++) {
			final GamepadButton button = layer.buttonOfCard(i, faces);
			final CommandCardIcon icon = this.ui.commandCard[i / MeleeUI.COMMAND_CARD_WIDTH][i
					% MeleeUI.COMMAND_CARD_WIDTH];
			if ((button != null) && isPressable(icon)) {
				renderInCorner(batch, button, icon.getRenderBounds(), CARD_MARK);
			}
		}
	}

	private void renderItems(final SpriteBatch batch, final GamepadLayer layer) {
		for (int i = 0; i < (MeleeUI.INVENTORY_HEIGHT * GamepadLayer.ITEM_COLUMNS); i++) {
			final GamepadButton button = layer.buttonOfItem(i);
			final CommandCardIcon icon = this.ui.inventoryIcons[i / GamepadLayer.ITEM_COLUMNS][i
					% GamepadLayer.ITEM_COLUMNS];
			if ((button != null) && (icon != null) && icon.isUsable()) {
				renderInCorner(batch, button, icon.getRenderBounds(), ITEM_MARK);
			}
		}
	}

	private void renderGroups(final SpriteBatch batch, final GamepadLayer layer, final GamepadFaces faces) {
		final ControlGroupBar bar = this.ui.groups.getControlGroupBar();
		if (bar == null) {
			return;
		}
		for (int slot = 0; slot < ControlGroupBar.SLOT_COUNT; slot++) {
			final GamepadButton button = layer.buttonOfGroup(slot, faces);
			if ((button != null) && bar.rowBounds(slot, this.row)) {
				final float width = this.row.width * GROUP_MARK;
				final float height = this.row.height * GROUP_MARK;
				renderMark(batch, button, this.row.x - (width * 0.6f), this.row.y + (this.row.height / 2), width,
						height);
			}
		}
	}

	/** In the lower left corner, which the key's letter and the number leave free. */
	private void renderInCorner(final SpriteBatch batch, final GamepadButton button, final Rectangle at,
			final float size) {
		final float width = at.width * size;
		final float height = at.height * size;
		renderMark(batch, button, at.x + (width / 2), at.y + (height / 2), width, height);
	}

	private void renderMark(final SpriteBatch batch, final GamepadButton button, final float middleX,
			final float middleY, final float width, final float height) {
		batch.setColor(GOLD);
		renderShape(batch, 0, false, false, middleX, middleY, width, height);
		batch.setColor(0.05f, 0.05f, 0.09f, 1);
		renderShape(batch, 0, false, false, middleX, middleY, width * FACE, height * FACE);
		batch.setColor(Color.WHITE);
		switch (button) {
		case DPAD_LEFT:
		case DPAD_RIGHT:
			renderShape(batch, 1, button == GamepadButton.DPAD_RIGHT, false, middleX, middleY, width * ARROW,
					height * ARROW);
			break;
		case DPAD_UP:
		case DPAD_DOWN:
			renderShape(batch, 2, false, button == GamepadButton.DPAD_DOWN, middleX, middleY, width * ARROW,
					height * ARROW);
			break;
		default:
			if ((this.font != null) && (button.print != null)) {
				this.glyphs.setText(this.font, button.print, Color.WHITE, 0, 1, false);
				this.font.draw(batch, this.glyphs, middleX, middleY + (this.glyphs.height / 2));
			}
			break;
		}
	}

	private void renderShape(final SpriteBatch batch, final int cell, final boolean flipX, final boolean flipY,
			final float middleX, final float middleY, final float width, final float height) {
		batch.draw(this.shapes, middleX - (width / 2), middleY - (height / 2), width, height, cell * CELL, 0, CELL,
				CELL, flipX, flipY);
	}

	private void load() {
		if (this.shapes != null) {
			return;
		}
		final Pixmap map = new Pixmap(3 * CELL, CELL, Pixmap.Format.RGBA8888);
		map.setColor(Color.WHITE);
		map.fillCircle(CELL / 2, CELL / 2, (CELL / 2) - 2);
		map.fillTriangle(CELL + 8, CELL / 2, CELL + 46, 8, CELL + 46, CELL - 8);
		map.fillTriangle((2 * CELL) + (CELL / 2), 8, (2 * CELL) + 8, 46, (3 * CELL) - 8, 46);
		this.shapes = new Texture(map);
		this.shapes.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
		map.dispose();
		this.font = this.ui.rootFrame.generateFont(0.0115f);
	}

	@Override
	public void dispose() {
		if (this.shapes != null) {
			this.shapes.dispose();
			this.shapes = null;
		}
	}
}
