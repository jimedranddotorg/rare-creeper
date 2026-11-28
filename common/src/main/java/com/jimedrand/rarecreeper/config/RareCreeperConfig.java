package com.jimedrand.rarecreeper.config;

public record RareCreeperConfig(
        int biomeSpawnWeight,
        int maxPackSize,
        double additionalSpawnPassChance,
        int maxActiveCreepersPerPlayer,
        boolean affectSpawners,
        boolean affectStructureSpawns,
        boolean preventBlockDestruction,
        boolean reduceExplosionParticles,
        double explosionDamageMultiplier,
        int hostileMobCap,
        int hostileSpawnIntervalTicks,
        int maxHostileSpawnDistance,
        boolean debugLogging
) {
    public static final int MIN_BIOME_WEIGHT = 0;
    public static final int MAX_BIOME_WEIGHT = 100;
    public static final int MIN_PACK_SIZE = 1;
    public static final int MAX_PACK_SIZE = 4;
    public static final int MIN_ACTIVE_CREEPERS_PER_PLAYER = -1;
    public static final int MAX_ACTIVE_CREEPERS_PER_PLAYER = 64;
    public static final int VANILLA_HOSTILE_MOB_CAP = 70;
    public static final int MIN_HOSTILE_SPAWN_INTERVAL = 1;
    public static final int MAX_HOSTILE_SPAWN_INTERVAL = 200;
    public static final int MIN_HOSTILE_SPAWN_DISTANCE = 24;
    public static final int MAX_HOSTILE_SPAWN_DISTANCE = 128;

    public RareCreeperConfig {
        biomeSpawnWeight = clamp(biomeSpawnWeight, MIN_BIOME_WEIGHT, MAX_BIOME_WEIGHT);
        maxPackSize = clamp(maxPackSize, MIN_PACK_SIZE, MAX_PACK_SIZE);
        additionalSpawnPassChance = clamp(additionalSpawnPassChance, 0.0, 1.0);
        maxActiveCreepersPerPlayer = clamp(
                maxActiveCreepersPerPlayer,
                MIN_ACTIVE_CREEPERS_PER_PLAYER,
                MAX_ACTIVE_CREEPERS_PER_PLAYER
        );
        explosionDamageMultiplier = clamp(explosionDamageMultiplier, 0.0, 2.0);
        hostileMobCap = clamp(hostileMobCap, 0, VANILLA_HOSTILE_MOB_CAP);
        hostileSpawnIntervalTicks = clamp(
                hostileSpawnIntervalTicks,
                MIN_HOSTILE_SPAWN_INTERVAL,
                MAX_HOSTILE_SPAWN_INTERVAL
        );
        maxHostileSpawnDistance = clamp(
                maxHostileSpawnDistance,
                MIN_HOSTILE_SPAWN_DISTANCE,
                MAX_HOSTILE_SPAWN_DISTANCE
        );
    }

    public static RareCreeperConfig defaults() {
        return new RareCreeperConfig(
                1,
                1,
                0.15,
                1,
                false,
                true,
                true,
                true,
                1.0,
                VANILLA_HOSTILE_MOB_CAP,
                1,
                MAX_HOSTILE_SPAWN_DISTANCE,
                false
        );
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }
}
