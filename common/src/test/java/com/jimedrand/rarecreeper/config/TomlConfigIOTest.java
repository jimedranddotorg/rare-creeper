package com.jimedrand.rarecreeper.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TomlConfigIOTest {

    @TempDir
    Path tempDir;

    @Test
    void loadOrCreate_createsDefaultTomlWhenMissing() throws IOException {
        Path configFile = tempDir.resolve("config/rare_creeper-common.toml");

        RareCreeperConfig loaded = TomlConfigIO.loadOrCreate(configFile);

        assertTrue(Files.exists(configFile));
        assertEquals(RareCreeperConfig.defaults(), loaded);
    }

    @Test
    void parse_roundTripsSerializedValuesAndIgnoresComments() {
        RareCreeperConfig custom = new RareCreeperConfig(
                2,
                2,
                0.05,
                3,
                true,
                false,
                false,
                false,
                0.5,
                35,
                6,
                64,
                true
        );

        String toml = TomlConfigIO.serialize(custom);
        RareCreeperConfig reparsed = TomlConfigIO.parse(toml);

        assertEquals(custom, reparsed);
    }

    @Test
    void parse_fallsBackToDefaultsOnMalformedAndMissingEntries() {
        String partial = """
                [creeper_spawning]
                biomeSpawnWeight = not_an_int
                maxPackSize = 2 # inline comment
                [hostile_mob_stability]
                hostileMobCap = 40
                """;

        RareCreeperConfig parsed = TomlConfigIO.parse(partial);

        assertAll(
                () -> assertEquals(RareCreeperConfig.defaults().biomeSpawnWeight(), parsed.biomeSpawnWeight()),
                () -> assertEquals(2, parsed.maxPackSize()),
                () -> assertEquals(40, parsed.hostileMobCap()),
                () -> assertEquals(RareCreeperConfig.defaults().additionalSpawnPassChance(), parsed.additionalSpawnPassChance(), 1e-9)
        );
    }
}
