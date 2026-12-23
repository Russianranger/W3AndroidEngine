package com.etheller.warsmash.input.gamepad;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.LongSupplier;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.etheller.warsmash.input.touch.VirtualCursor;
import com.etheller.warsmash.input.touch.VirtualModifiers;

/**
 * Plays the game with a gamepad: the right stick moves a pointer of its own, the left one the camera, and each button
 * does what {@link GamepadSettings} gives it. The platform tells the {@link #state()} on its own thread what the pad
 * does; on the render thread that becomes the keys, clicks and pointer moves of a mouse and a keyboard for whichever
 * screen owns libGDX input, and what a {@link GamepadTarget} offers beyond them. Fingers, a pen and a mouse go on
 * working beside it: the pointer belongs to whatever moved it last.
 */
public final class GamepadInput {
	/** How long a control group's button is held to make the selection that group, instead of selecting it. */
	static final long GROUP_HOLD_MS = 450;
	/** How often a held zoom button turns the wheel. */
	private static final long ZOOM_REPEAT_MS = 90;
	/** Units walk under a pointer at rest, and the camera glides on for a moment: what is under it is asked again. */
	static final long HOVER_REFRESH_MS = 100;
	private static final float CAMERA_CURVE = 1.4f;
	/** How far from a unit the pointer still takes it, in screen heights. */
	private static final float SNAP = 0.022f;

	private static volatile GamepadInput installed;

	private static final class Event {
		/** The button by its print, or null when everything is let go of. */
		final GamepadButton button;
		final boolean down;

		Event(final GamepadButton button, final boolean down) {
			this.button = button;
			this.down = down;
		}
	}

	/** What a button was pressed for. Its release ends just that, also when a shoulder button changed meanwhile. */
	private static final class Hold {
		boolean down;
		GamepadAction action = GamepadAction.NONE;
		/** The screen that got the key or the click and is told of its end. */
		InputProcessor screen;
		int key;
		int click = -1;
		/** The control group the button stands for, until it is selected or made. */
		int group = -1;
		long since;

		void clear() {
			this.down = false;
			this.action = GamepadAction.NONE;
			this.screen = null;
			this.key = 0;
			this.click = -1;
			this.group = -1;
		}
	}

	private final LongSupplier clock;
	private final Queue<Event> events = new ConcurrentLinkedQueue<>();
	private final GamepadState state;

	// The render thread's side.
	private final Hold[] holds = new Hold[GamepadButton.values().length];
	private GamepadLayer layer = GamepadLayer.NONE;
	private final GamepadStick cameraStick = new GamepadStick();
	private final GamepadPointer pointer = new GamepadPointer();
	private int sentX;
	private int sentY;
	private long sentAt;
	private InputProcessor sentTo;

	/** @param clock milliseconds that only ever grow, for example Android's uptime */
	public GamepadInput(final GamepadSettings settings, final LongSupplier clock) {
		this.clock = clock;
		this.state = new GamepadState(settings, new GamepadState.Listener() {
			@Override
			public void button(final GamepadButton button, final boolean down) {
				GamepadInput.this.events.add(new Event(button, down));
			}

			@Override
			public void allReleased() {
				GamepadInput.this.events.add(new Event(null, false));
			}
		});
		for (int i = 0; i < this.holds.length; i++) {
			this.holds[i] = new Hold();
		}
	}

	public static void install(final GamepadInput pad) {
		installed = pad;
		VirtualModifiers.setGamepadShift(false);
	}

	/** Takes the pad out, unless another one is in its place already. */
	public static void uninstall(final GamepadInput pad) {
		if (installed == pad) {
			install(null);
		}
	}

	public static GamepadInput installed() {
		return installed;
	}

	/** Where the platform tells what the pad does, on its own thread. */
	public GamepadState state() {
		return this.state;
	}

	public static void drainInstalled() {
		final GamepadInput pad = installed;
		if (pad != null) {
			pad.drain(Gdx.graphics.getDeltaTime());
		}
	}

	/** What the interface labels its buttons for: the layer of the held shoulder buttons, if labels are wanted. */
	public static GamepadLayer labelledLayer() {
		final GamepadInput pad = installed;
		return (pad == null) || !pad.state.settings().buttonLabels ? GamepadLayer.NONE : pad.layer;
	}

	public static GamepadFaces installedFaces() {
		final GamepadInput pad = installed;
		return pad == null ? GamepadFaces.XBOX : pad.state.faces();
	}

	/** How far from a unit the pointer still takes it, in pixels; 0 while the pointer is not the gamepad's. */
	public static float snapPx() {
		final GamepadInput pad = installed;
		return (pad == null) || !pad.state.settings().snapToUnits || !VirtualCursor.isGamepad() ? 0
				: Gdx.graphics.getHeight() * SNAP;
	}

	void drain(final float deltaTime) {
		Event event;
		while ((event = this.events.poll()) != null) {
			if (event.button == null) {
				letGoOfAll();
			}
			else if (event.down) {
				press(event.button);
			}
			else {
				release(this.holds[event.button.ordinal()], true);
			}
			updateLayer();
		}
		if (this.sentTo != Gdx.input.getInputProcessor()) {
			// A game that was left must not be kept for the pointer's sake.
			this.sentTo = null;
		}
		final long now = this.clock.getAsLong();
		updateHolds(now);
		final boolean scrolling = scrollCamera();
		movePointer(deltaTime, scrolling, now);
	}

	private void updateLayer() {
		boolean groups = false;
		boolean card = false;
		for (final Hold hold : this.holds) {
			groups |= hold.action == GamepadAction.GROUP_LAYER;
			card |= hold.action == GamepadAction.CARD_LAYER;
		}
		this.layer = GamepadLayer.of(groups, card);
		VirtualModifiers.setGamepadShift(this.layer == GamepadLayer.GROUPS);
	}

	private void press(final GamepadButton button) {
		final Hold hold = this.holds[button.ordinal()];
		if (hold.down) {
			return;
		}
		final GamepadAction action = this.state.settings().action(button);
		hold.down = true;
		hold.since = this.clock.getAsLong();
		if ((action == GamepadAction.GROUP_LAYER) || (action == GamepadAction.CARD_LAYER)) {
			hold.action = action;
			return;
		}
		final InputProcessor screen = Gdx.input.getInputProcessor();
		if (screen == null) {
			return;
		}
		final GamepadTarget game = GamepadTarget.of(screen);
		final GamepadFaces faces = this.state.faces();
		if (this.layer.takes(button, faces)) {
			final int item = this.layer.itemIndex(button);
			if (item >= 0) {
				pressKey(hold, screen, itemKey(item));
			}
			else if (this.layer.groupSlot(button, faces) >= 0) {
				hold.group = this.layer.groupSlot(button, faces);
			}
			else if (game != null) {
				game.pressCommandCard(this.layer.cardIndex(button, faces));
			}
			return;
		}
		hold.action = action;
		act(hold, screen, game);
	}

	private void act(final Hold hold, final InputProcessor screen, final GamepadTarget game) {
		switch (hold.action) {
		case NONE:
			break;
		case LEFT_CLICK:
			if (pointerShown(screen, game)) {
				pressClick(hold, screen, Input.Buttons.LEFT);
			}
			break;
		case RIGHT_CLICK:
			if (pointerShown(screen, game)) {
				pressClick(hold, screen, Input.Buttons.RIGHT);
			}
			break;
		case ATTACK_MOVE:
			if (pointerShown(screen, game) && !isClickHeld(Input.Buttons.LEFT)
					&& ((game == null) || !game.attackMove(this.pointer.x(), this.pointer.y()))) {
				pressClick(hold, screen, Input.Buttons.LEFT);
			}
			break;
		case SAME_TYPE:
			if (pointerShown(screen, game) && (game != null)
					&& game.isSelectingAt(this.pointer.x(), this.pointer.y())) {
				clickSameType(hold, screen);
			}
			break;
		case ZOOM_IN:
		case ZOOM_OUT:
			hold.screen = screen;
			zoom(hold);
			break;
		case GAME_MENU:
			if (game != null) {
				game.pressMenu();
			}
			else {
				pressKey(hold, screen, hold.action.key);
			}
			break;
		case CANCEL:
			if ((game == null) || !game.closeWindow()) {
				pressKey(hold, screen, hold.action.key);
			}
			break;
		default:
			if (hold.action.orderId != 0) {
				if (game != null) {
					game.pressOrder(hold.action.orderId);
				}
			}
			else if (hold.action.key != 0) {
				pressKey(hold, screen, hold.action.key);
			}
			break;
		}
	}

	private static void pressKey(final Hold hold, final InputProcessor screen, final int key) {
		hold.key = key;
		hold.screen = screen;
		screen.keyDown(key);
	}

	/** The keypad's two left columns give the six items, as they lie. */
	private static int itemKey(final int item) {
		final int row = item / GamepadLayer.ITEM_COLUMNS;
		final int column = item % GamepadLayer.ITEM_COLUMNS;
		return Input.Keys.NUMPAD_1 + ((2 - row) * 3) + column;
	}

	private static void zoom(final Hold hold) {
		hold.screen.scrolled(0, hold.action == GamepadAction.ZOOM_IN ? -1 : 1);
	}

	/**
	 * A click acts where the player sees the pointer. While a finger had the game the pointer was not drawn, so the
	 * first press in a game only brings it back; the other screens have nothing a stray click could spoil.
	 */
	private boolean pointerShown(final InputProcessor screen, final GamepadTarget game) {
		if (VirtualCursor.isGamepad() && this.pointer.isPlaced()) {
			return true;
		}
		showPointer();
		send(screen, this.clock.getAsLong());
		return game == null;
	}

	private void pressClick(final Hold hold, final InputProcessor screen, final int button) {
		if (isClickHeld(button)) {
			return;
		}
		hold.click = button;
		hold.screen = screen;
		screen.touchDown(this.pointer.x(), this.pointer.y(), 0, button);
	}

	private void clickSameType(final Hold hold, final InputProcessor screen) {
		if (isClickHeld(Input.Buttons.LEFT)) {
			return;
		}
		VirtualModifiers.setGamepadControl(true);
		try {
			pressClick(hold, screen, Input.Buttons.LEFT);
			releaseClick(hold);
		}
		finally {
			VirtualModifiers.setGamepadControl(false);
		}
	}

	private boolean isClickHeld(final int button) {
		for (final Hold hold : this.holds) {
			if (hold.click == button) {
				return true;
			}
		}
		return false;
	}

	/** Only the screen that saw the press sees the release; one that is gone by now may be taken apart already. */
	private static boolean isStillThere(final InputProcessor screen) {
		return (screen != null) && (Gdx.input.getInputProcessor() == screen);
	}

	private void releaseClick(final Hold hold) {
		final int button = hold.click;
		hold.click = -1;
		if (isStillThere(hold.screen)) {
			hold.screen.touchUp(this.pointer.x(), this.pointer.y(), 0, button);
		}
	}

	/** @param meant whether the player let go of the button, which a short press on a control group waits for */
	private void release(final Hold hold, final boolean meant) {
		if (!hold.down) {
			return;
		}
		if (hold.click >= 0) {
			releaseClick(hold);
		}
		if ((hold.key != 0) && isStillThere(hold.screen)) {
			hold.screen.keyUp(hold.key);
		}
		if ((hold.group >= 0) && meant) {
			final GamepadTarget game = GamepadTarget.of(Gdx.input.getInputProcessor());
			if (game != null) {
				game.selectGroup(hold.group);
			}
		}
		hold.clear();
	}

	private void letGoOfAll() {
		for (final Hold hold : this.holds) {
			release(hold, false);
		}
	}

	private void updateHolds(final long now) {
		for (final Hold hold : this.holds) {
			if (!hold.down) {
				continue;
			}
			if ((hold.group >= 0) && ((now - hold.since) >= GROUP_HOLD_MS)) {
				final GamepadTarget game = GamepadTarget.of(Gdx.input.getInputProcessor());
				if (game != null) {
					game.assignGroup(hold.group);
				}
				hold.group = -1;
			}
			if (((hold.action == GamepadAction.ZOOM_IN) || (hold.action == GamepadAction.ZOOM_OUT))
					&& ((now - hold.since) >= ZOOM_REPEAT_MS) && isStillThere(hold.screen)) {
				hold.since = now;
				zoom(hold);
			}
		}
	}

	/** @return whether the left stick moves the camera now, and with it the world under the pointer */
	private boolean scrollCamera() {
		final GamepadSettings settings = this.state.settings();
		this.cameraStick.set(this.state.leftX(), this.state.leftY(), settings.deadZone(), CAMERA_CURVE);
		if (!this.cameraStick.isPushed()) {
			return false;
		}
		final GamepadTarget game = GamepadTarget.of(Gdx.input.getInputProcessor());
		final float speed = settings.cameraFactor();
		return (game != null) && game.scrollCamera(this.cameraStick.x() * speed, -this.cameraStick.y() * speed);
	}

	private void movePointer(final float deltaTime, final boolean scrolling, final long now) {
		if (this.pointer.push(this.state.rightX(), this.state.rightY(), this.state.settings(), deltaTime,
				Gdx.graphics.getWidth(), Gdx.graphics.getHeight())) {
			showPointer();
		}
		else if (!VirtualCursor.isGamepad() || !this.pointer.isPlaced()) {
			return;
		}
		final InputProcessor screen = Gdx.input.getInputProcessor();
		if ((screen != null) && (scrolling || (screen != this.sentTo) || (this.pointer.x() != this.sentX)
				|| (this.pointer.y() != this.sentY) || ((now - this.sentAt) >= HOVER_REFRESH_MS))) {
			send(screen, now);
		}
	}

	/** The pointer is the gamepad's from now on. */
	private void showPointer() {
		this.pointer.keepInside(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
		VirtualCursor.gamepadAt(this.pointer.x(), this.pointer.y());
		if (this.state.settings().edgeScroll) {
			VirtualCursor.mouseAt(this.pointer.x(), this.pointer.y());
		}
		else {
			// Where a mouse was left the camera would go on scrolling.
			VirtualCursor.mouseGone();
		}
	}

	private void send(final InputProcessor screen, final long now) {
		this.sentX = this.pointer.x();
		this.sentY = this.pointer.y();
		this.sentAt = now;
		this.sentTo = screen;
		for (final Hold hold : this.holds) {
			if ((hold.click >= 0) && (hold.screen == screen)) {
				screen.touchDragged(this.sentX, this.sentY, 0);
				return;
			}
		}
		screen.mouseMoved(this.sentX, this.sentY);
	}
}
