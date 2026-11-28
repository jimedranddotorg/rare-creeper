package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class ForgeConfigBridge {
    private static Configuration configFile;

    private ForgeConfigBridge() {
    }

    public static void init(File suggestedFile) {
        configFile = new Configuration(suggestedFile);
        reload();
    }

    public static void reload() {
        if (configFile == null) {
            return;
        }
        configFile.load();
        RareCreeperConfig d = RareCreeperConfig.defaults();

        int biomeSpawnWeight = configFile.getInt(
                "biomeSpawnWeight", "creeper_spawning", d.biomeSpawnWeight(),
                RareCreeperConfig.MIN_BIOME_WEIGHT, RareCreeperConfig.MAX_BIOME_WEIGHT,
                "Weight in biome MONSTER spawn lists (vanilla is 100; 0 removes natural Creeper spawns completely)."
        );
        int maxPackSize = configFile.getInt(
                "maxPackSize", "creeper_spawning", d.maxPackSize(),
                RareCreeperConfig.MIN_PACK_SIZE, RareCreeperConfig.MAX_PACK_SIZE,
                "Maximum Creepers spawned per pack attempt (vanilla is 4)."
        );
        double additionalSpawnPassChance = configFile.getFloat(
                "additionalSpawnPassChance", "creeper_spawning", (float) d.additionalSpawnPassChance(),
                0.0f, 1.0f,
                "Extra pass chance applied after biome weight selection (0.0 disables natural spawns, 1.0 skips extra roll)."
        );
        int maxActiveCreepersPerPlayer = configFile.getInt(
                "maxActiveCreepersPerPlayer", "creeper_spawning", d.maxActiveCreepersPerPlayer(),
                RareCreeperConfig.MIN_ACTIVE_CREEPERS_PER_PLAYER, RareCreeperConfig.MAX_ACTIVE_CREEPERS_PER_PLAYER,
                "Maximum active Creepers allowed per online player (-1 disables the cap)."
        );
        boolean affectSpawners = configFile.getBoolean(
                "affectSpawners", "creeper_spawning", d.affectSpawners(),
                "Whether mob spawners are also throttled by additionalSpawnPassChance and the active cap."
        );
        boolean affectStructureSpawns = configFile.getBoolean(
                "affectStructureSpawns", "creeper_spawning", d.affectStructureSpawns(),
                "Whether structure-based spawns are also throttled."
        );

        boolean preventBlockDestruction = configFile.getBoolean(
                "preventBlockDestruction", "creeper_explosions", d.preventBlockDestruction(),
                "Prevent Creeper explosions from breaking blocks without disabling mobGriefing."
        );
        boolean reduceExplosionParticles = configFile.getBoolean(
                "reduceExplosionParticles", "creeper_explosions", d.reduceExplosionParticles(),
                "Reduce heavy particle bursts from Creeper explosions."
        );
        double explosionDamageMultiplier = configFile.getFloat(
                "explosionDamageMultiplier", "creeper_explosions", (float) d.explosionDamageMultiplier(),
                0.0f, 2.0f,
                "Multiplier for Creeper explosion blast/damage radius (0.0 to 2.0)."
        );

        int hostileMobCap = configFile.getInt(
                "hostileMobCap", "hostile_mob_stability", d.hostileMobCap(),
                0, RareCreeperConfig.VANILLA_HOSTILE_MOB_CAP,
                "Global MONSTER mob cap per player chunk area (vanilla is 70)."
        );
        int hostileSpawnIntervalTicks = configFile.getInt(
                "hostileSpawnIntervalTicks", "hostile_mob_stability", d.hostileSpawnIntervalTicks(),
                RareCreeperConfig.MIN_HOSTILE_SPAWN_INTERVAL, RareCreeperConfig.MAX_HOSTILE_SPAWN_INTERVAL,
                "Ticks between natural MONSTER spawn cycles (vanilla is 1)."
        );
        int maxHostileSpawnDistance = configFile.getInt(
                "maxHostileSpawnDistance", "hostile_mob_stability", d.maxHostileSpawnDistance(),
                RareCreeperConfig.MIN_HOSTILE_SPAWN_DISTANCE, RareCreeperConfig.MAX_HOSTILE_SPAWN_DISTANCE,
                "Maximum distance in blocks from the nearest player where MONSTER natural spawns are allowed."
        );
        boolean debugLogging = configFile.getBoolean(
                "debugLogging", "hostile_mob_stability", d.debugLogging(),
                "Log Creeper spawn decisions and explosion protections for debugging."
        );

        if (configFile.hasChanged()) {
            configFile.save();
        }

        RareCreeperConfig updated = new RareCreeperConfig(
                biomeSpawnWeight,
                maxPackSize,
                additionalSpawnPassChance,
                maxActiveCreepersPerPlayer,
                affectSpawners,
                affectStructureSpawns,
                preventBlockDestruction,
                reduceExplosionParticles,
                explosionDamageMultiplier,
                hostileMobCap,
                hostileSpawnIntervalTicks,
                maxHostileSpawnDistance,
                debugLogging
        );
        RareCreeperRuntime.setConfig(updated);
        RareCreeperForge.applyHostileCap(updated.hostileMobCap());
        if (RareCreeperForge.logger != null) {
            RareCreeperForge.logger.info("Loaded {} config: {}", RareCreeperConstants.MOD_NAME, updated);
        }
    }
}
