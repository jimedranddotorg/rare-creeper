package com.jimedrand.rarecreeper.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class TomlConfigIO {
    private TomlConfigIO() {
    }

    public static RareCreeperConfig loadOrCreate(Path file) throws IOException {
        if (Files.exists(file)) {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            RareCreeperConfig parsed = parse(content);
            // Rewrite cleanly if keys were missing or out of bounds so the file reflects valid values.
            String normalized = serialize(parsed);
            if (!content.equals(normalized) && parsedMissingKeys(content)) {
                write(file, normalized);
            }
            return parsed;
        }
        RareCreeperConfig defaults = RareCreeperConfig.defaults();
        write(file, serialize(defaults));
        return defaults;
    }

    public static RareCreeperConfig parse(String content) {
        RareCreeperConfig d = RareCreeperConfig.defaults();
        Map<String, String> values = new HashMap<>();
        String section = "";

        for (String rawLine : content.split("\\R")) {
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).trim();
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            String val = line.substring(eq + 1).trim();
            String fullKey = section.isEmpty() ? key : section + "." + key;
            values.put(fullKey, val);
        }

        return new RareCreeperConfig(
                parseInt(values, "creeper_spawning.biomeSpawnWeight", d.biomeSpawnWeight()),
                parseInt(values, "creeper_spawning.maxPackSize", d.maxPackSize()),
                parseDouble(values, "creeper_spawning.additionalSpawnPassChance", d.additionalSpawnPassChance()),
                parseInt(values, "creeper_spawning.maxActiveCreepersPerPlayer", d.maxActiveCreepersPerPlayer()),
                parseBoolean(values, "creeper_spawning.affectSpawners", d.affectSpawners()),
                parseBoolean(values, "creeper_spawning.affectStructureSpawns", d.affectStructureSpawns()),
                parseBoolean(values, "creeper_explosions.preventBlockDestruction", d.preventBlockDestruction()),
                parseBoolean(values, "creeper_explosions.reduceExplosionParticles", d.reduceExplosionParticles()),
                parseDouble(values, "creeper_explosions.explosionDamageMultiplier", d.explosionDamageMultiplier()),
                parseInt(values, "hostile_mob_stability.hostileMobCap", d.hostileMobCap()),
                parseInt(values, "hostile_mob_stability.hostileSpawnIntervalTicks", d.hostileSpawnIntervalTicks()),
                parseInt(values, "hostile_mob_stability.maxHostileSpawnDistance", d.maxHostileSpawnDistance()),
                parseBoolean(values, "hostile_mob_stability.debugLogging", d.debugLogging())
        );
    }

    public static String serialize(RareCreeperConfig c) {
        return String.format(Locale.ROOT, """
                # Rare Creeper configuration
                # For low-end PCs avoiding Peaceful difficulty, try:
                #   hostileMobCap = 35
                #   hostileSpawnIntervalTicks = 5
                #   maxHostileSpawnDistance = 64

                [creeper_spawning]
                # Weight in biome MONSTER spawn lists (vanilla is 100; 0 removes natural Creeper spawns completely).
                biomeSpawnWeight = %d
                # Maximum Creepers spawned per pack attempt (vanilla is 4).
                maxPackSize = %d
                # Extra pass chance applied after biome weight selection (0.0 disables natural spawns, 1.0 skips extra roll).
                additionalSpawnPassChance = %s
                # Maximum active Creepers allowed per online player (-1 disables the cap).
                maxActiveCreepersPerPlayer = %d
                # Whether mob spawners are also throttled by additionalSpawnPassChance and the active cap.
                affectSpawners = %s
                # Whether structure-based spawns are also throttled.
                affectStructureSpawns = %s

                [creeper_explosions]
                # Prevent Creeper explosions from breaking blocks and dropping item bursts without disabling mobGriefing.
                preventBlockDestruction = %s
                # Reduce heavy particle bursts from Creeper explosions.
                reduceExplosionParticles = %s
                # Multiplier for Creeper explosion blast/damage radius (0.0 to 2.0).
                explosionDamageMultiplier = %s

                [hostile_mob_stability]
                # Global MONSTER mob cap per player chunk area (vanilla is 70; lower to 30-40 to reduce entity rendering/AI lag).
                hostileMobCap = %d
                # Ticks between natural MONSTER spawn cycles (vanilla is 1; higher values cut spawner CPU overhead).
                hostileSpawnIntervalTicks = %d
                # Maximum distance in blocks from the nearest player where MONSTER natural spawns are allowed (vanilla is 128).
                maxHostileSpawnDistance = %d
                # Log Creeper spawn decisions and explosion protections for debugging.
                debugLogging = %s
                """,
                c.biomeSpawnWeight(),
                c.maxPackSize(),
                formatDouble(c.additionalSpawnPassChance()),
                c.maxActiveCreepersPerPlayer(),
                c.affectSpawners(),
                c.affectStructureSpawns(),
                c.preventBlockDestruction(),
                c.reduceExplosionParticles(),
                formatDouble(c.explosionDamageMultiplier()),
                c.hostileMobCap(),
                c.hostileSpawnIntervalTicks(),
                c.maxHostileSpawnDistance(),
                c.debugLogging()
        );
    }

    private static boolean parsedMissingKeys(String content) {
        String[] requiredKeys = {
                "biomeSpawnWeight",
                "maxPackSize",
                "additionalSpawnPassChance",
                "maxActiveCreepersPerPlayer",
                "affectSpawners",
                "affectStructureSpawns",
                "preventBlockDestruction",
                "reduceExplosionParticles",
                "explosionDamageMultiplier",
                "hostileMobCap",
                "hostileSpawnIntervalTicks",
                "maxHostileSpawnDistance",
                "debugLogging"
        };
        for (String key : requiredKeys) {
            if (!content.contains(key)) {
                return true;
            }
        }
        return false;
    }

    private static void write(Path file, String text) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }

    private static String stripComment(String line) {
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"' && (i == 0 || line.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            } else if (ch == '#' && !inQuotes) {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static int parseInt(Map<String, String> values, String key, int fallback) {
        String raw = values.get(key);
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(unquote(raw));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double parseDouble(Map<String, String> values, String key, double fallback) {
        String raw = values.get(key);
        if (raw == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(unquote(raw));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean parseBoolean(Map<String, String> values, String key, boolean fallback) {
        String raw = values.get(key);
        if (raw == null) {
            return fallback;
        }
        String clean = unquote(raw).toLowerCase(Locale.ROOT);
        if ("true".equals(clean)) {
            return true;
        }
        if ("false".equals(clean)) {
            return false;
        }
        return fallback;
    }

    private static String unquote(String raw) {
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            return raw.substring(1, raw.length() - 1);
        }
        return raw;
    }

    private static String formatDouble(double value) {
        if (value == Math.rint(value)) {
            return String.format(Locale.ROOT, "%.1f", value);
        }
        return Double.toString(value);
    }
}
