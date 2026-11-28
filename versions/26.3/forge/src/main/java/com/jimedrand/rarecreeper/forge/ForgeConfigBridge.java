package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public final class ForgeConfigBridge {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.IntValue BIOME_SPAWN_WEIGHT;
    private static final ForgeConfigSpec.IntValue MAX_PACK_SIZE;
    private static final ForgeConfigSpec.DoubleValue ADDITIONAL_SPAWN_PASS_CHANCE;
    private static final ForgeConfigSpec.IntValue MAX_ACTIVE_CREEPERS_PER_PLAYER;
    private static final ForgeConfigSpec.BooleanValue AFFECT_SPAWNERS;
    private static final ForgeConfigSpec.BooleanValue AFFECT_STRUCTURE_SPAWNS;

    private static final ForgeConfigSpec.BooleanValue PREVENT_BLOCK_DESTRUCTION;
    private static final ForgeConfigSpec.BooleanValue REDUCE_EXPLOSION_PARTICLES;
    private static final ForgeConfigSpec.DoubleValue EXPLOSION_DAMAGE_MULTIPLIER;

    private static final ForgeConfigSpec.IntValue HOSTILE_MOB_CAP;
    private static final ForgeConfigSpec.IntValue HOSTILE_SPAWN_INTERVAL_TICKS;
    private static final ForgeConfigSpec.IntValue MAX_HOSTILE_SPAWN_DISTANCE;
    private static final ForgeConfigSpec.BooleanValue DEBUG_LOGGING;

    static {
        RareCreeperConfig d = RareCreeperConfig.defaults();
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("creeper_spawning");
        BIOME_SPAWN_WEIGHT = builder
                .comment("Weight in biome MONSTER spawn lists (vanilla is 100; 0 removes natural Creeper spawns completely).")
                .defineInRange("biomeSpawnWeight", d.biomeSpawnWeight(), RareCreeperConfig.MIN_BIOME_WEIGHT, RareCreeperConfig.MAX_BIOME_WEIGHT);
        MAX_PACK_SIZE = builder
                .comment("Maximum Creepers spawned per pack attempt (vanilla is 4).")
                .defineInRange("maxPackSize", d.maxPackSize(), RareCreeperConfig.MIN_PACK_SIZE, RareCreeperConfig.MAX_PACK_SIZE);
        ADDITIONAL_SPAWN_PASS_CHANCE = builder
                .comment("Extra pass chance applied after biome weight selection (0.0 disables natural spawns, 1.0 skips extra roll).")
                .defineInRange("additionalSpawnPassChance", d.additionalSpawnPassChance(), 0.0, 1.0);
        MAX_ACTIVE_CREEPERS_PER_PLAYER = builder
                .comment("Maximum active Creepers allowed per online player (-1 disables the cap).")
                .defineInRange("maxActiveCreepersPerPlayer", d.maxActiveCreepersPerPlayer(), RareCreeperConfig.MIN_ACTIVE_CREEPERS_PER_PLAYER, RareCreeperConfig.MAX_ACTIVE_CREEPERS_PER_PLAYER);
        AFFECT_SPAWNERS = builder
                .comment("Whether mob spawners are also throttled by additionalSpawnPassChance and the active cap.")
                .define("affectSpawners", d.affectSpawners());
        AFFECT_STRUCTURE_SPAWNS = builder
                .comment("Whether structure-based spawns are also throttled.")
                .define("affectStructureSpawns", d.affectStructureSpawns());
        builder.pop();

        builder.push("creeper_explosions");
        PREVENT_BLOCK_DESTRUCTION = builder
                .comment("Prevent Creeper explosions from breaking blocks and dropping item bursts without disabling mobGriefing.")
                .define("preventBlockDestruction", d.preventBlockDestruction());
        REDUCE_EXPLOSION_PARTICLES = builder
                .comment("Reduce heavy particle bursts from Creeper explosions.")
                .define("reduceExplosionParticles", d.reduceExplosionParticles());
        EXPLOSION_DAMAGE_MULTIPLIER = builder
                .comment("Multiplier for Creeper explosion blast/damage radius (0.0 to 2.0).")
                .defineInRange("explosionDamageMultiplier", d.explosionDamageMultiplier(), 0.0, 2.0);
        builder.pop();

        builder.push("hostile_mob_stability");
        HOSTILE_MOB_CAP = builder
                .comment("Global MONSTER mob cap per player chunk area (vanilla is 70; lower to 30-40 to reduce entity rendering/AI lag).")
                .defineInRange("hostileMobCap", d.hostileMobCap(), 0, RareCreeperConfig.VANILLA_HOSTILE_MOB_CAP);
        HOSTILE_SPAWN_INTERVAL_TICKS = builder
                .comment("Ticks between natural MONSTER spawn cycles (vanilla is 1; higher values cut spawner CPU overhead).")
                .defineInRange("hostileSpawnIntervalTicks", d.hostileSpawnIntervalTicks(), RareCreeperConfig.MIN_HOSTILE_SPAWN_INTERVAL, RareCreeperConfig.MAX_HOSTILE_SPAWN_INTERVAL);
        MAX_HOSTILE_SPAWN_DISTANCE = builder
                .comment("Maximum distance in blocks from the nearest player where MONSTER natural spawns are allowed (vanilla is 128).")
                .defineInRange("maxHostileSpawnDistance", d.maxHostileSpawnDistance(), RareCreeperConfig.MIN_HOSTILE_SPAWN_DISTANCE, RareCreeperConfig.MAX_HOSTILE_SPAWN_DISTANCE);
        DEBUG_LOGGING = builder
                .comment("Log Creeper spawn decisions and explosion protections for debugging.")
                .define("debugLogging", d.debugLogging());
        builder.pop();

        SPEC = builder.build();
    }

    private ForgeConfigBridge() {
    }

    public static RareCreeperConfig toConfig() {
        return new RareCreeperConfig(
                BIOME_SPAWN_WEIGHT.get(),
                MAX_PACK_SIZE.get(),
                ADDITIONAL_SPAWN_PASS_CHANCE.get(),
                MAX_ACTIVE_CREEPERS_PER_PLAYER.get(),
                AFFECT_SPAWNERS.get(),
                AFFECT_STRUCTURE_SPAWNS.get(),
                PREVENT_BLOCK_DESTRUCTION.get(),
                REDUCE_EXPLOSION_PARTICLES.get(),
                EXPLOSION_DAMAGE_MULTIPLIER.get(),
                HOSTILE_MOB_CAP.get(),
                HOSTILE_SPAWN_INTERVAL_TICKS.get(),
                MAX_HOSTILE_SPAWN_DISTANCE.get(),
                DEBUG_LOGGING.get()
        );
    }
}
