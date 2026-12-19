package com.etheller.warsmash.viewer5.handlers.w3x;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.etheller.warsmash.datasources.FolderDataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.util.StringBundle;

/** The game constants of a mission: the game's, then its campaign's, then its own map's. */
class CampaignMiscDataTest {
	private static void write(final Path folder, final String name, final String text) throws IOException {
		final Path file = folder.resolve(name);
		Files.createDirectories(file.getParent());
		Files.write(file, text.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	void campaignConstantsComeBeforeTheMapsOwn(@TempDir final Path folder) throws IOException {
		for (final String name : new String[] { "UI\\MiscData.txt", "Units\\MiscData.txt", "Units\\MiscGame.txt",
				"UI\\MiscUI.txt", "UI\\SoundInfo\\MiscData.txt" }) {
			write(folder, name.replace('\\', '/'), "[Misc]\nGameKey=game\n");
		}
		write(folder, "war3campaignMisc.txt", "[Misc]\nItemStackingEnabled=1\nShared=campaign\n");
		write(folder, "war3mapMisc.txt", "[Misc]\nShared=map\n");
		final DataTable misc = MapViewerLoading.readMiscData(new FolderDataSource(folder), null);
		assertEquals("1", misc.get("Misc").getField("ItemStackingEnabled"));
		assertEquals("map", misc.get("Misc").getField("Shared"));
		assertEquals("game", misc.get("Misc").getField("GameKey"));
	}
}
