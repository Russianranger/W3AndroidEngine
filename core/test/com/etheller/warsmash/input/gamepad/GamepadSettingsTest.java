package com.etheller.warsmash.input.gamepad;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.util.StringBundle;

class GamepadSettingsTest {
	private static GamepadSettings ini(final String text) throws IOException {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		table.readTXT(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), true);
		return GamepadSettings.fromIni(table.get(GamepadSettings.SECTION));
	}

	@Test
	void withoutASectionThePadPlaysTheUsualWay() throws IOException {
		final GamepadSettings settings = ini("[Touch]\nTouchLayout=Smart\n");
		assertTrue(settings.enabled);
		assertTrue(settings.snapToUnits);
		assertTrue(settings.buttonLabels);
		assertFalse(settings.edgeScroll);
		assertFalse(settings.swapFaces);
		assertNull(settings.faces);
		assertEquals(1f, settings.cursorFactor());
		assertEquals(1f, settings.cameraFactor());
		assertEquals(0.15f, settings.deadZone(), 1e-6f);
		for (final GamepadButton button : GamepadButton.values()) {
			assertEquals(button.usual, settings.action(button));
		}
	}

	@Test
	void theUsualLayout() {
		final GamepadSettings settings = GamepadSettings.defaults();
		assertEquals(GamepadAction.LEFT_CLICK, settings.action(GamepadButton.RT));
		assertEquals(GamepadAction.RIGHT_CLICK, settings.action(GamepadButton.LT));
		assertEquals(GamepadAction.GAME_MENU, settings.action(GamepadButton.START));
		assertEquals(GamepadAction.ATTACK_MOVE, settings.action(GamepadButton.A));
		assertEquals(GamepadAction.CANCEL, settings.action(GamepadButton.B));
		assertEquals(GamepadAction.IDLE_WORKER, settings.action(GamepadButton.X));
		assertEquals(GamepadAction.NEXT_SUBGROUP, settings.action(GamepadButton.Y));
		assertEquals(GamepadAction.HERO_1, settings.action(GamepadButton.DPAD_LEFT));
		assertEquals(GamepadAction.HERO_2, settings.action(GamepadButton.DPAD_UP));
		assertEquals(GamepadAction.HERO_3, settings.action(GamepadButton.DPAD_RIGHT));
		assertEquals(GamepadAction.TOWN_HALL, settings.action(GamepadButton.DPAD_DOWN));
		assertEquals(GamepadAction.LAST_ALERT, settings.action(GamepadButton.L3));
		assertEquals(GamepadAction.SAME_TYPE, settings.action(GamepadButton.R3));
		assertEquals(GamepadAction.QUESTS, settings.action(GamepadButton.SELECT));
		assertEquals(GamepadAction.GROUP_LAYER, settings.action(GamepadButton.LB));
		assertEquals(GamepadAction.CARD_LAYER, settings.action(GamepadButton.RB));
	}

	@Test
	void theConfigurationIsReadAsOptionsWritesIt() throws IOException {
		final StringBuilder text = new StringBuilder("[Gamepad]\n");
		text.append(GamepadSettings.KEY_ENABLED).append("=").append(GamepadSettings.flagText(false)).append('\n');
		text.append(GamepadSettings.KEY_EDGE_SCROLL).append("=").append(GamepadSettings.flagText(true)).append('\n');
		text.append(GamepadSettings.KEY_LABELS).append("=").append(GamepadSettings.flagText(false)).append('\n');
		text.append(GamepadSettings.KEY_SNAP).append("=").append(GamepadSettings.flagText(false)).append('\n');
		text.append(GamepadSettings.KEY_SWAP).append("=").append(GamepadSettings.flagText(true)).append('\n');
		text.append(GamepadSettings.KEY_FACES).append("=Nintendo\n");
		text.append(GamepadSettings.KEY_CURSOR_SPEED).append("=5\n");
		text.append(GamepadSettings.KEY_CAMERA_SPEED).append("=1\n");
		text.append(GamepadSettings.KEY_DEAD_ZONE).append("=25\n");
		// Each button gets the action after its usual one.
		final GamepadAction[] actions = GamepadAction.values();
		for (final GamepadButton button : GamepadButton.values()) {
			text.append(button.iniKey).append("=")
					.append(actions[(button.usual.ordinal() + 1) % actions.length].iniValue).append('\n');
		}
		final GamepadSettings settings = ini(text.toString());
		assertFalse(settings.enabled);
		assertTrue(settings.edgeScroll);
		assertFalse(settings.buttonLabels);
		assertFalse(settings.snapToUnits);
		assertTrue(settings.swapFaces);
		assertEquals(GamepadFaces.Layout.NINTENDO, settings.faces);
		assertEquals(5, settings.cursorSpeedStep);
		assertEquals(1, settings.cameraSpeedStep);
		assertEquals(0.25f, settings.deadZone(), 1e-6f);
		for (final GamepadButton button : GamepadButton.values()) {
			assertEquals(actions[(button.usual.ordinal() + 1) % actions.length], settings.action(button), button.name());
		}
	}

	@Test
	void aValueThatMakesNoSenseIsTheUsualOne() throws IOException {
		final GamepadSettings settings = ini("[Gamepad]\nEnabled=maybe\nCursorSpeed=fast\nCameraSpeed=99\n"
				+ "DeadZone=0\nA=Dance\nB=\nRT=hero1\n");
		assertTrue(settings.enabled);
		assertEquals(GamepadSettings.DEFAULT_SPEED_STEP, settings.cursorSpeedStep);
		assertEquals(GamepadSettings.SPEED_STEPS, settings.cameraSpeedStep);
		assertEquals(GamepadSettings.MIN_DEAD_ZONE, settings.deadZonePercent);
		assertEquals(GamepadAction.ATTACK_MOVE, settings.action(GamepadButton.A));
		assertEquals(GamepadAction.CANCEL, settings.action(GamepadButton.B));
		assertEquals(GamepadAction.HERO_1, settings.action(GamepadButton.RT));
	}

	@Test
	void theNamesInTheConfigurationAreUnique() {
		final Set<String> names = new HashSet<>();
		for (final GamepadAction action : GamepadAction.values()) {
			assertTrue(names.add(action.iniValue.toLowerCase(java.util.Locale.ROOT)), action.iniValue);
		}
		names.clear();
		for (final GamepadButton button : GamepadButton.values()) {
			assertTrue(names.add(button.iniKey.toLowerCase(java.util.Locale.ROOT)), button.iniKey);
		}
		for (final String key : new String[] { GamepadSettings.KEY_ENABLED, GamepadSettings.KEY_CURSOR_SPEED,
			GamepadSettings.KEY_CAMERA_SPEED, GamepadSettings.KEY_DEAD_ZONE, GamepadSettings.KEY_SNAP,
			GamepadSettings.KEY_EDGE_SCROLL, GamepadSettings.KEY_LABELS, GamepadSettings.KEY_FACES,
			GamepadSettings.KEY_SWAP }) {
			assertTrue(names.add(key.toLowerCase(java.util.Locale.ROOT)), key);
		}
	}
}
