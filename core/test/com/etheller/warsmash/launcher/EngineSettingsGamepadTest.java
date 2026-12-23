package com.etheller.warsmash.launcher;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.etheller.warsmash.input.gamepad.GamepadAction;
import com.etheller.warsmash.input.gamepad.GamepadButton;
import com.etheller.warsmash.input.gamepad.GamepadFaces;
import com.etheller.warsmash.input.gamepad.GamepadSettings;

/** The gamepad's settings as Options stores them beside the others in warsmash.ini. */
class EngineSettingsGamepadTest {
	@TempDir
	Path folder;
	private File ini;
	private EngineSettings engine;

	@BeforeEach
	void setUp() throws IOException {
		this.ini = this.folder.resolve("warsmash.ini").toFile();
		Files.write(this.ini.toPath(), "[DataSources]\nCount=0\n\n[Touch]\nTouchLayout=Smart\n"
				.getBytes(StandardCharsets.UTF_8));
		this.engine = new EngineSettings(this.folder.toFile(), "Player", this.ini);
	}

	@Test
	void whatWasNeverSetIsTheUsualWay() {
		final GamepadSettings settings = this.engine.gamepadSettings();
		assertTrue(settings.enabled);
		assertEquals(GamepadAction.ATTACK_MOVE, settings.action(GamepadButton.A));
	}

	@Test
	void aChangeIsKeptAndLeavesTheOtherSectionsAlone() throws IOException {
		this.engine.setGamepad(GamepadSettings.KEY_CURSOR_SPEED, "5");
		this.engine.setGamepad(GamepadSettings.KEY_FACES, GamepadFaces.Layout.XBOX.iniValue());
		this.engine.setGamepad(GamepadButton.X.iniKey, GamepadAction.PATROL.iniValue);
		this.engine.setGamepad(GamepadButton.X.iniKey, GamepadAction.STOP.iniValue);
		final GamepadSettings settings = new EngineSettings(this.folder.toFile(), "Player", this.ini)
				.gamepadSettings();
		assertEquals(5, settings.cursorSpeedStep);
		assertEquals(GamepadFaces.Layout.XBOX, settings.faces);
		assertEquals(GamepadAction.STOP, settings.action(GamepadButton.X));
		assertEquals(GamepadAction.NEXT_SUBGROUP, settings.action(GamepadButton.Y));
		assertEquals("Smart", this.engine.touch("TouchLayout", ""));
		final String text = new String(Files.readAllBytes(this.ini.toPath()), StandardCharsets.UTF_8);
		assertTrue(text.startsWith("[DataSources]\nCount=0\n"), text);
	}

	@Test
	void theButtonsAreGivenBackWhatTheyUsuallyDo() {
		for (final GamepadButton button : GamepadButton.values()) {
			this.engine.setGamepad(button.iniKey, GamepadAction.NONE.iniValue);
		}
		this.engine.setGamepad(GamepadSettings.KEY_FACES, GamepadFaces.Layout.XBOX.iniValue());
		this.engine.setGamepad(GamepadSettings.KEY_SWAP, GamepadSettings.flagText(true));
		this.engine.setGamepad(GamepadSettings.KEY_DEAD_ZONE, "30");
		this.engine.resetGamepadButtons();
		final GamepadSettings settings = this.engine.gamepadSettings();
		for (final GamepadButton button : GamepadButton.values()) {
			assertEquals(button.usual, settings.action(button), button.name());
		}
		assertNull(settings.faces);
		assertFalse(settings.swapFaces);
		assertEquals(30, settings.deadZonePercent);
	}

	@Test
	void aNewConfigurationKeepsTheSection() {
		this.engine.setGamepad(GamepadSettings.KEY_EDGE_SCROLL, GamepadSettings.flagText(true));
		final String kept = EngineSettings.ownSections(this.ini);
		assertTrue(kept.contains("[Gamepad]\nEdgeScroll=On\n"), kept);
		assertFalse(kept.contains("DataSources"), kept);
	}
}
