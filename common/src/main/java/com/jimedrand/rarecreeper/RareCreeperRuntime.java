package com.jimedrand.rarecreeper;

import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import com.jimedrand.rarecreeper.policy.CreeperTracker;
import com.jimedrand.rarecreeper.policy.ExplosionPolicy;
import com.jimedrand.rarecreeper.policy.ModStats;
import com.jimedrand.rarecreeper.policy.SpawnPolicy;

import java.util.Locale;

public final class RareCreeperRuntime {
    private static volatile RareCreeperConfig config = RareCreeperConfig.defaults();
    private static volatile SpawnPolicy spawnPolicy = new SpawnPolicy(config);
    private static volatile ExplosionPolicy explosionPolicy = new ExplosionPolicy(config);

    private static final CreeperTracker CREEPER_TRACKER = new CreeperTracker();
    private static final ModStats STATS = new ModStats();

    private RareCreeperRuntime() {
    }

    public static RareCreeperConfig getConfig() {
        return config;
    }

    public static void setConfig(RareCreeperConfig updated) {
        RareCreeperConfig safe = updated != null ? updated : RareCreeperConfig.defaults();
        config = safe;
        spawnPolicy = new SpawnPolicy(safe);
        explosionPolicy = new ExplosionPolicy(safe);
    }

    public static SpawnPolicy getSpawnPolicy() {
        return spawnPolicy;
    }

    public static ExplosionPolicy getExplosionPolicy() {
        return explosionPolicy;
    }

    public static CreeperTracker getTracker() {
        return CREEPER_TRACKER;
    }

    public static ModStats getStats() {
        return STATS;
    }

    public static String formatStatus(String dimensionId) {
        RareCreeperConfig c = config;
        int active = CREEPER_TRACKER.getCount(dimensionId);
        return String.format(
                Locale.ROOT,
                "[Rare Creeper] Active in %s: %d | Cap/player: %d | Biome weight: %d (max pack %d) | "
                        + "Extra pass: %.2f | Hostile cap: %d | Spawn interval: %dt | Max dist: %d | "
                        + "Block protection: %s | Allowed/Denied checks: %d/%d | Explosions protected: %d",
                dimensionId,
                active,
                c.maxActiveCreepersPerPlayer(),
                c.biomeSpawnWeight(),
                c.maxPackSize(),
                c.additionalSpawnPassChance(),
                c.hostileMobCap(),
                c.hostileSpawnIntervalTicks(),
                c.maxHostileSpawnDistance(),
                c.preventBlockDestruction(),
                STATS.getCreeperChecksAllowed(),
                STATS.getCreeperChecksDenied(),
                STATS.getCreeperExplosionsProtected()
        );
    }
}
