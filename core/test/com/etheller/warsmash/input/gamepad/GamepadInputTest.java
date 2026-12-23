package com.etheller.warsmash.input.gamepad;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.etheller.warsmash.input.touch.TouchInputRouter;
import com.etheller.warsmash.input.touch.VirtualCursor;
import com.etheller.warsmash.input.touch.VirtualModifiers;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/** The pad as the game sees it: clicks at its pointer, keys, and the layers of the shoulder buttons. */
class GamepadInputTest {
	private static final int WIDTH = 2000;
	private static final int HEIGHT = 1000;
	private static final float FRAME = 0.02f;

	private final List<String> calls = new ArrayList<>();
	private final Game game = new Game();
	private final Menu menu = new Menu();
	private InputProcessor screen = this.game;
	private long now = 1000;
	private Input savedInput;
	private Graphics savedGraphics;
	private GamepadInput pad;

	/** A menu: keys and clicks only. */
	private class Menu extends InputAdapter {
		@Override
		public boolean keyDown(final int key) {
			GamepadInputTest.this.calls.add("key " + Input.Keys.toString(key));
			return true;
		}

		@Override
		public boolean keyUp(final int key) {
			GamepadInputTest.this.calls.add("keyup " + Input.Keys.toString(key));
			return true;
		}

		@Override
		public boolean touchDown(final int x, final int y, final int pointer, final int button) {
			GamepadInputTest.this.calls.add("down" + button + "@" + x + "," + y + modifiers());
			return false;
		}

		@Override
		public boolean touchUp(final int x, final int y, final int pointer, final int button) {
			GamepadInputTest.this.calls.add("up" + button + "@" + x + "," + y + modifiers());
			return false;
		}

		@Override
		public boolean mouseMoved(final int x, final int y) {
			GamepadInputTest.this.calls.add("move@" + x + "," + y);
			return false;
		}

		@Override
		public boolean touchDragged(final int x, final int y, final int pointer) {
			GamepadInputTest.this.calls.add("drag@" + x + "," + y);
			return false;
		}

		@Override
		public boolean scrolled(final float x, final float y) {
			GamepadInputTest.this.calls.add("wheel " + (int) y);
			return false;
		}

		private String modifiers() {
			return (VirtualModifiers.isShiftDown() ? " shift" : "") + (VirtualModifiers.isControlDown() ? " ctrl" : "");
		}
	}

	private final class Game extends Menu implements GamepadTarget {
		private boolean attacks = true;
		private boolean selects = true;
		private boolean camera = true;
		private boolean cancels;

		@Override
		public void pressCommandCard(final int index) {
			GamepadInputTest.this.calls.add("card " + index);
		}

		@Override
		public void pressOrder(final int orderId) {
			GamepadInputTest.this.calls.add("order " + orderId);
		}

		@Override
		public boolean attackMove(final int x, final int y) {
			if (this.attacks) {
				GamepadInputTest.this.calls.add("attack@" + x + "," + y);
			}
			return this.attacks;
		}

		@Override
		public boolean isSelectingAt(final int x, final int y) {
			return this.selects;
		}

		@Override
		public void selectGroup(final int slot) {
			GamepadInputTest.this.calls.add("group " + slot);
		}

		@Override
		public void assignGroup(final int slot) {
			GamepadInputTest.this.calls.add("make group " + slot);
		}

		@Override
		public boolean scrollCamera(final float right, final float up) {
			if (this.camera) {
				GamepadInputTest.this.calls.add("camera " + Math.round(right * 100) + "," + Math.round(up * 100));
			}
			return this.camera;
		}

		@Override
		public void pressMenu() {
			GamepadInputTest.this.calls.add("menu");
		}

		@Override
		public boolean cancel() {
			final boolean cancelled = this.cancels;
			this.cancels = false;
			return cancelled;
		}
	}

	@BeforeEach
	void setUp() {
		this.savedInput = Gdx.input;
		this.savedGraphics = Gdx.graphics;
		Gdx.input = (Input) Proxy.newProxyInstance(Input.class.getClassLoader(), new Class<?>[] { Input.class },
				(proxy, method, args) -> method.getName().equals("getInputProcessor") ? this.screen : null);
		Gdx.graphics = (Graphics) Proxy.newProxyInstance(Graphics.class.getClassLoader(),
				new Class<?>[] { Graphics.class }, (proxy, method, args) -> {
					switch (method.getName()) {
					case "getWidth":
						return WIDTH;
					case "getHeight":
						return HEIGHT;
					case "getDeltaTime":
						return FRAME;
					default:
						return null;
					}
				});
		VirtualCursor.mouseGone();
		TouchInputRouter.mouseUsed();
		install(Map.of());
	}

	private void install(final Map<String, String> values) {
		this.pad = new GamepadInput(GamepadSettings.parse(values::get), () -> this.now);
		GamepadInput.install(this.pad);
	}

	@AfterEach
	void tearDown() {
		GamepadInput.install(null);
		VirtualCursor.mouseGone();
		TouchInputRouter.mouseUsed();
		Gdx.input = this.savedInput;
		Gdx.graphics = this.savedGraphics;
	}

	/** A frame of the game; the clock hardly moves, so that nothing that waits for it comes in between. */
	private void frame() {
		this.now++;
		GamepadInput.drainInstalled();
	}

	private void press(final GamepadButton button) {
		this.pad.state().button(button, true);
		frame();
	}

	private void letGo(final GamepadButton button) {
		this.pad.state().button(button, false);
		frame();
	}

	/** Shows the pointer in the middle of the screen, as a nudge of the stick does, and forgets how it came there. */
	private void showPointer() {
		press(GamepadButton.RT);
		letGo(GamepadButton.RT);
		assertTrue(VirtualCursor.isGamepad());
		this.calls.clear();
	}

	private List<String> taken() {
		final List<String> taken = new ArrayList<>(this.calls);
		this.calls.clear();
		return taken;
	}

	// ---- the pointer

	@Test
	void theRightStickMovesAPointerFromTheMiddleOfTheScreen() {
		this.pad.state().sticks(0, 0, 1, 0);
		frame();
		final int way = Math.round(HEIGHT * GamepadPointer.SPEED * FRAME);
		assertEquals(List.of("move@" + ((WIDTH / 2) + way) + "," + (HEIGHT / 2)), taken());
		assertTrue(VirtualCursor.isGamepad());
		assertFalse(VirtualCursor.isCursorHidden());
		assertEquals((WIDTH / 2) + way, VirtualCursor.getX());
		assertEquals(HEIGHT / 2, VirtualCursor.getY());
	}

	@Test
	void thePointerStopsAtTheEdgesAndGainsSpeedOnTheWay() {
		this.pad.state().sticks(0, 0, 1, 1);
		int before = WIDTH / 2;
		int first = 0;
		int last = 0;
		for (int i = 0; i < 30; i++) {
			frame();
			if (i == 0) {
				first = VirtualCursor.getX() - before;
			}
			last = VirtualCursor.getX() - before;
			before = VirtualCursor.getX();
		}
		assertTrue(last > first, first + " then " + last);
		for (int i = 0; i < 100; i++) {
			frame();
		}
		assertEquals(WIDTH - 1, VirtualCursor.getX());
		assertEquals(HEIGHT - 1, VirtualCursor.getY());
	}

	@Test
	void theSpeedFollowsTheSetting() {
		install(Map.of(GamepadSettings.KEY_CURSOR_SPEED, "1"));
		this.pad.state().sticks(0, 0, 1, 0);
		frame();
		assertEquals((WIDTH / 2) + Math.round(HEIGHT * GamepadPointer.SPEED * FRAME / 2), VirtualCursor.getX());
	}

	@Test
	void aPointerAtRestAsksWhatIsUnderItNowAndThen() {
		showPointer();
		frame();
		assertEquals(List.of(), taken());
		this.now += GamepadInput.HOVER_REFRESH_MS;
		frame();
		assertEquals(List.of("move@1000,500"), taken());
	}

	@Test
	void onlyWithTheOptionDoesThePointerScrollAtTheEdges() {
		VirtualCursor.mouseAt(0, 0);
		showPointer();
		assertFalse(VirtualCursor.isMouseOver());
		install(Map.of(GamepadSettings.KEY_EDGE_SCROLL, "On"));
		this.pad.state().sticks(0, 0, -1, 0);
		frame();
		assertTrue(VirtualCursor.isMouseOver());
		assertEquals(VirtualCursor.getX(), VirtualCursor.getMouseX());
	}

	@Test
	void anotherPointerTakesOverAndTheStickTakesItBack() {
		showPointer();
		TouchInputRouter.mouseUsed();
		assertFalse(VirtualCursor.isGamepad());
		this.now += 500;
		frame();
		assertEquals(List.of(), taken());
		this.pad.state().sticks(0, 0, 0, -1);
		frame();
		assertTrue(VirtualCursor.isGamepad());
	}

	@Test
	void unitsAreSnappedToOnlyWithThePadsPointerAndTheOption() {
		assertEquals(0, GamepadInput.snapPx());
		showPointer();
		assertTrue(GamepadInput.snapPx() > 0);
		this.pad.state().setSettings(GamepadSettings.parse(Map.of(GamepadSettings.KEY_SNAP, "Off")::get));
		assertEquals(0, GamepadInput.snapPx());
	}

	// ---- clicks

	@Test
	void theTriggersClickAtThePointer() {
		showPointer();
		press(GamepadButton.RT);
		letGo(GamepadButton.RT);
		press(GamepadButton.LT);
		letGo(GamepadButton.LT);
		assertEquals(List.of("down0@1000,500", "up0@1000,500", "down1@1000,500", "up1@1000,500"), taken());
	}

	@Test
	void holdingTheTriggerDrawsABox() {
		showPointer();
		press(GamepadButton.RT);
		this.pad.state().sticks(0, 0, 1, 0);
		frame();
		this.pad.state().sticks(0, 0, 0, 0);
		letGo(GamepadButton.RT);
		assertEquals(List.of("down0@1000,500", "drag@1024,500", "up0@1024,500"), taken());
	}

	@Test
	void theFirstPressInAGameOnlyBringsAHiddenPointerBack() {
		press(GamepadButton.RT);
		letGo(GamepadButton.RT);
		assertEquals(List.of("move@1000,500"), taken());
		press(GamepadButton.RT);
		assertEquals(List.of("down0@1000,500"), taken());
	}

	@Test
	void aMenuTakesTheFirstPressToo() {
		this.screen = this.menu;
		press(GamepadButton.A);
		letGo(GamepadButton.A);
		assertEquals(List.of("move@1000,500", "down0@1000,500", "up0@1000,500"), taken());
	}

	@Test
	void aTriggerThatReportsAnAxisClicksOnceAndHoldsOn() {
		showPointer();
		this.pad.state().triggers(0, 0.45f);
		frame();
		assertEquals(List.of(), taken());
		this.pad.state().triggers(0, 0.55f);
		frame();
		// The same trigger reports its key as well; a little slack on the way does not let go.
		this.pad.state().button(GamepadButton.RT, true);
		this.pad.state().triggers(0, 0.4f);
		frame();
		this.pad.state().triggers(0, 0.1f);
		frame();
		assertEquals(List.of("down0@1000,500"), taken());
		letGo(GamepadButton.RT);
		assertEquals(List.of("up0@1000,500"), taken());
	}

	@Test
	void twoButtonsForTheSameClickMakeOne() {
		this.game.attacks = false;
		showPointer();
		press(GamepadButton.RT);
		press(GamepadButton.A);
		letGo(GamepadButton.A);
		letGo(GamepadButton.RT);
		assertEquals(List.of("down0@1000,500", "up0@1000,500"), taken());
	}

	@Test
	void sameTypeIsAClickWithCtrl() {
		showPointer();
		press(GamepadButton.R3);
		letGo(GamepadButton.R3);
		assertEquals(List.of("down0@1000,500 ctrl", "up0@1000,500 ctrl"), taken());
		assertFalse(VirtualModifiers.isControlDown());
		this.game.selects = false;
		press(GamepadButton.R3);
		assertEquals(List.of(), taken());
	}

	// ---- keys and orders

	@Test
	void aSendsTheSelectionToAttackOrClicks() {
		showPointer();
		press(GamepadButton.A);
		letGo(GamepadButton.A);
		assertEquals(List.of("attack@1000,500"), taken());
		this.game.attacks = false;
		press(GamepadButton.A);
		letGo(GamepadButton.A);
		assertEquals(List.of("down0@1000,500", "up0@1000,500"), taken());
	}

	@Test
	void theOtherButtonsAreKeys() {
		final Object[][] keys = { { GamepadButton.B, Input.Keys.ESCAPE }, { GamepadButton.X, Input.Keys.F8 },
			{ GamepadButton.Y, Input.Keys.TAB }, { GamepadButton.DPAD_LEFT, Input.Keys.F1 },
			{ GamepadButton.DPAD_UP, Input.Keys.F2 }, { GamepadButton.DPAD_RIGHT, Input.Keys.F3 },
			{ GamepadButton.DPAD_DOWN, Input.Keys.BACKSPACE }, { GamepadButton.L3, Input.Keys.SPACE },
			{ GamepadButton.SELECT, Input.Keys.F9 } };
		for (final Object[] pair : keys) {
			final String key = Input.Keys.toString((Integer) pair[1]);
			press((GamepadButton) pair[0]);
			assertEquals(List.of("key " + key), taken());
			letGo((GamepadButton) pair[0]);
			assertEquals(List.of("keyup " + key), taken());
		}
	}

	@Test
	void startOpensTheGameMenuAndIsBackElsewhere() {
		press(GamepadButton.START);
		letGo(GamepadButton.START);
		assertEquals(List.of("menu"), taken());
		this.screen = this.menu;
		press(GamepadButton.START);
		letGo(GamepadButton.START);
		assertEquals(List.of("key " + Input.Keys.toString(Input.Keys.BACK),
				"keyup " + Input.Keys.toString(Input.Keys.BACK)), taken());
	}

	@Test
	void bCancelsWhatTheGameHasBeforeItIsEscape() {
		this.game.cancels = true;
		press(GamepadButton.B);
		letGo(GamepadButton.B);
		assertEquals(List.of(), taken());
		press(GamepadButton.B);
		assertEquals(List.of("key Escape"), taken());
	}

	@Test
	void theHatIsTheDpad() {
		this.pad.state().hat(-1, 0);
		frame();
		assertEquals(List.of("key F1"), taken());
		// Reported a second time as a key, and rolled over to up.
		this.pad.state().button(GamepadButton.DPAD_LEFT, true);
		this.pad.state().hat(0, -1);
		this.pad.state().button(GamepadButton.DPAD_LEFT, false);
		frame();
		assertEquals(List.of("key F2", "keyup F1"), taken());
	}

	@Test
	void aButtonCanBeGivenAnOrderOrTheWheel() {
		install(Map.of("X", "Stop", "Y", "ZoomIn", "B", "ZoomOut", "A", "None"));
		press(GamepadButton.X);
		letGo(GamepadButton.X);
		press(GamepadButton.A);
		letGo(GamepadButton.A);
		assertEquals(List.of("order " + OrderIds.stop), taken());
		press(GamepadButton.Y);
		for (int i = 0; i < 2; i++) {
			this.now += 100;
			frame();
			frame();
		}
		letGo(GamepadButton.Y);
		press(GamepadButton.B);
		assertEquals(List.of("wheel -1", "wheel -1", "wheel -1", "wheel 1"), taken());
	}

	// ---- the camera

	@Test
	void theLeftStickMovesTheCameraAndTheWorldUnderThePointer() {
		showPointer();
		this.pad.state().sticks(0, -1, 0, 0);
		frame();
		assertEquals(List.of("camera 0,100", "move@1000,500"), taken());
		this.game.camera = false;
		frame();
		assertEquals(List.of(), taken());
	}

	@Test
	void theCameraSpeedFollowsTheSetting() {
		install(Map.of(GamepadSettings.KEY_CAMERA_SPEED, "5"));
		this.pad.state().sticks(1, 0, 0, 0);
		frame();
		assertEquals(List.of("camera 200,0"), taken());
	}

	// ---- the layers

	@Test
	void leftShoulderIsShiftForClicksAndGroupsForTheOtherButtons() {
		showPointer();
		press(GamepadButton.LB);
		press(GamepadButton.LT);
		letGo(GamepadButton.LT);
		press(GamepadButton.DPAD_UP);
		letGo(GamepadButton.DPAD_UP);
		press(GamepadButton.A);
		letGo(GamepadButton.A);
		letGo(GamepadButton.LB);
		assertEquals(List.of("down1@1000,500 shift", "up1@1000,500 shift", "group 1", "group 6"), taken());
		assertFalse(VirtualModifiers.isShiftDown());
	}

	@Test
	void aLongPressMakesTheGroup() {
		press(GamepadButton.LB);
		press(GamepadButton.DPAD_LEFT);
		this.now += GamepadInput.GROUP_HOLD_MS;
		frame();
		frame();
		letGo(GamepadButton.DPAD_LEFT);
		assertEquals(List.of("make group 0"), taken());
	}

	@Test
	void aGroupIsSelectedAlsoWhenTheShoulderIsLetGoOfFirst() {
		press(GamepadButton.LB);
		press(GamepadButton.DPAD_RIGHT);
		letGo(GamepadButton.LB);
		letGo(GamepadButton.DPAD_RIGHT);
		assertEquals(List.of("group 3"), taken());
	}

	@Test
	void rightShoulderPressesTheCommandCard() {
		press(GamepadButton.RB);
		assertEquals(GamepadLayer.CARD, GamepadInput.labelledLayer());
		press(GamepadButton.DPAD_RIGHT);
		letGo(GamepadButton.DPAD_RIGHT);
		press(GamepadButton.X);
		letGo(GamepadButton.X);
		assertEquals(List.of("card 3", "card 8"), taken());
		assertFalse(VirtualModifiers.isShiftDown());
	}

	@Test
	void bothShouldersReachTheMiddleRowAndTheItems() {
		press(GamepadButton.LB);
		press(GamepadButton.RB);
		assertEquals(GamepadLayer.MORE, GamepadInput.labelledLayer());
		assertFalse(VirtualModifiers.isShiftDown());
		press(GamepadButton.B);
		letGo(GamepadButton.B);
		assertEquals(List.of("card 7"), taken());
		final GamepadButton[] items = { GamepadButton.DPAD_LEFT, GamepadButton.DPAD_UP, GamepadButton.DPAD_DOWN,
			GamepadButton.DPAD_RIGHT, GamepadButton.L3, GamepadButton.R3 };
		final int[] keypad = { 7, 8, 4, 5, 1, 2 };
		for (int i = 0; i < items.length; i++) {
			press(items[i]);
			letGo(items[i]);
			final String key = Input.Keys.toString(Input.Keys.NUMPAD_0 + keypad[i]);
			assertEquals(List.of("key " + key, "keyup " + key), taken());
		}
		letGo(GamepadButton.LB);
		assertEquals(GamepadLayer.CARD, GamepadInput.labelledLayer());
		letGo(GamepadButton.RB);
		assertEquals(GamepadLayer.NONE, GamepadInput.labelledLayer());
	}

	@Test
	void noLabelsWithoutTheOption() {
		install(Map.of(GamepadSettings.KEY_LABELS, "Off"));
		press(GamepadButton.RB);
		assertEquals(GamepadLayer.NONE, GamepadInput.labelledLayer());
		press(GamepadButton.DPAD_LEFT);
		assertEquals(List.of("card 0"), taken());
	}

	// ---- pads that come and go

	@Test
	void theThorsLettersCountInItsXboxStyleToo() {
		this.pad.state().setPad(0x2020, 0x0112);
		showPointer();
		// The button printed A comes in as B.
		press(GamepadButton.B);
		letGo(GamepadButton.B);
		assertEquals(List.of("attack@1000,500"), taken());
		press(GamepadButton.RB);
		// The left button is printed Y and comes in as X.
		press(GamepadButton.X);
		assertEquals(List.of("card 8"), taken());
		assertEquals(GamepadButton.Y,
				GamepadInput.labelledLayer().buttonOfCard(8, GamepadInput.installedFaces()));
	}

	@Test
	void aPadOfTwoDevicesHoldsItsButtonsAndLetsGoOfTheRightOnes() {
		showPointer();
		press(GamepadButton.RT);
		press(GamepadButton.X);
		assertEquals(List.of("down0@1000,500", "key F8"), taken());
		// The sticks report as another device, whose face buttons would have other names.
		this.pad.state().setPad(0x2020, 0x0112);
		this.pad.state().sticks(0, 0, 1, 0);
		frame();
		this.pad.state().sticks(0, 0, 0, 0);
		letGo(GamepadButton.X);
		letGo(GamepadButton.RT);
		assertEquals(List.of("drag@1024,500", "keyup F8", "up0@1024,500"), taken());
	}

	@Test
	void leavingTheGameLetsGoOfEverything() {
		showPointer();
		press(GamepadButton.RT);
		press(GamepadButton.LB);
		press(GamepadButton.DPAD_LEFT);
		press(GamepadButton.L3);
		this.pad.state().sticks(1, 1, 1, 1);
		this.pad.state().releaseAll();
		taken();
		frame();
		// The group's button was not let go of by the player, so it selects nothing.
		assertEquals(List.of("up0@1000,500 shift", "keyup Space"), taken());
		assertFalse(VirtualModifiers.isShiftDown());
		// The buttons that come up afterwards were let go of already, and a new press counts again.
		letGo(GamepadButton.RT);
		assertEquals(List.of(), taken());
		press(GamepadButton.RT);
		assertEquals(List.of("down0@1000,500"), taken());
	}

	@Test
	void aScreenThatIsGoneGetsNoRelease() {
		showPointer();
		press(GamepadButton.RT);
		press(GamepadButton.Y);
		taken();
		this.screen = this.menu;
		letGo(GamepadButton.RT);
		letGo(GamepadButton.Y);
		assertEquals(List.of("move@1000,500"), taken());
	}

	@Test
	void newSettingsTakeEffectAtOnce() {
		press(GamepadButton.LB);
		this.pad.state().setSettings(GamepadSettings.parse(Map.of("X", "Hero2")::get));
		frame();
		assertEquals(GamepadLayer.NONE, GamepadInput.labelledLayer());
		assertFalse(VirtualModifiers.isShiftDown());
		press(GamepadButton.X);
		assertEquals(List.of("key F2"), taken());
	}

	@Test
	void nothingHappensWithoutAScreen() {
		this.screen = null;
		for (final GamepadButton button : GamepadButton.values()) {
			press(button);
		}
		this.pad.state().sticks(1, 1, 1, 1);
		frame();
		this.pad.state().releaseAll();
		frame();
		assertEquals(List.of(), taken());
	}
}
