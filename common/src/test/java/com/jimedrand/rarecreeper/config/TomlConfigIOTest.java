package com.jimedrand.rarecreeper.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TomlConfigIOTest {
    @Test
    void loadOrCreate_createsDefaultTomlWhenMissing(@TempDir Path tempDir) throws IOException {
        Path configFile = tempDir.resolve("nested").resolve("rare_creeper-common.toml");
        RareCreeperConfig loaded = TomlConfigIO.loadOrCreate(configFile);

        assertTrue(Files.exists(configFile));
        assertEquals(RareCreeperConfig.defaults(), loaded);
    }

    @Test
    void parse_roundTripsSerializedValuesAndIgnoresComments() {
        RareCreeperConfig custom = new RareCreeperConfig(
                3, 2, 0.25, 2,
                false, false, false, false, 0.5,
                35, 5, 64, true
        );
        String serialized = TomlConfigIO.serialize(custom);
        RareCreeperConfig reparsed = TomlConfigIO.parse(serialized);

        assertEquals(custom, reparsed);
        assertFalse(reparsed.affectSpawners());
    }

    @Test
    void parse_fallsBackToDefaultsOnMalformedAndMissingEntries() throws IOException {
        String raw =
                "[creeper_spawning]\n"
                        + "biomeSpawnWeight = 4 # inline comment\n"
                        + "additionalSpawnPassChance = not_a_number\n"
                        + "[hostile_mob_stability]\n"
                        + "hostileMobCap = 40\n";
        RareCreeperConfig parsed = TomlConfigIO.parse(raw);

        assertEquals(4, parsed.biomeSpawnWeight());
        assertEquals(RareCreeperConfig.defaults().additionalSpawnPassChance(), parsed.additionalSpawnPassChance());
        assertEquals(40, parsed.hostileMobCap());
        assertEquals(RareCreeperConfig.defaults().maxPackSize(), parsed.maxPackSize());
    }
}
