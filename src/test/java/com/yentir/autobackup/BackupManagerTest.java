package com.yentir.autobackup;

import carpet.patches.EntityPlayerMPFake;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackupManagerTest {
	private final BackupManager manager = new BackupManager(new BackupConfig());

	private static class RealPlayer {
	}

	@Test
	void emptyServer_neverTriggersBackup() {
		assertFalse(manager.hasPlayerForBackup(List.of()));

		BackupConfig config = new BackupConfig();
		config.ignoreCarpetFakePlayers = false;
		manager.setConfig(config);
		assertFalse(manager.hasPlayerForBackup(List.of()));
	}

	@Test
	void defaultConfig_ignoresCarpetPlayers() {
		assertFalse(manager.hasPlayerForBackup(List.of(new EntityPlayerMPFake(), new EntityPlayerMPFake())));
	}

	@Test
	void filterDisabled_countsBothCarpetAndRealPlayers() {
		BackupConfig config = new BackupConfig();
		config.ignoreCarpetFakePlayers = false;
		manager.setConfig(config);
		assertTrue(manager.hasPlayerForBackup(List.of(new EntityPlayerMPFake())));
		assertTrue(manager.hasPlayerForBackup(List.of(new RealPlayer())));
	}

	@Test
	void reload_reenablesFilterForPlayersAlreadyOnline() {
		List<?> players = List.of(new EntityPlayerMPFake());
		BackupConfig config = new BackupConfig();
		config.ignoreCarpetFakePlayers = false;
		manager.setConfig(config);
		assertTrue(manager.hasPlayerForBackup(players));

		manager.setConfig(new BackupConfig());
		assertFalse(manager.hasPlayerForBackup(players));
	}

	@Test
	void defaultConfig_countsRealPlayer() {
		assertTrue(manager.hasPlayerForBackup(List.of(new RealPlayer())));
	}

	@Test
	void defaultConfig_mixedUntilLastRealPlayerLeaves() {
		EntityPlayerMPFake fake = new EntityPlayerMPFake();
		assertTrue(manager.hasPlayerForBackup(List.of(fake, new RealPlayer())));
		assertFalse(manager.hasPlayerForBackup(List.of(fake)));
	}
}
