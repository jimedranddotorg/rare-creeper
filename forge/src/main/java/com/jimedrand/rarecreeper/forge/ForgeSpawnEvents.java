package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import com.jimedrand.rarecreeper.policy.CreeperTracker;
import com.jimedrand.rarecreeper.policy.ExplosionPolicy;
import com.jimedrand.rarecreeper.policy.SpawnKind;
import com.jimedrand.rarecreeper.policy.SpawnPolicy;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityLeaveWorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class ForgeSpawnEvents {
    private ForgeSpawnEvents() {
    }

    @SubscribeEvent
    public static void onBiomeLoad(BiomeLoadingEvent event) {
        List<MobSpawnSettings.SpawnerData> monsters = event.getSpawns().getSpawner(MobCategory.MONSTER);
        if (monsters.isEmpty()) {
            return;
        }
        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();
        for (int i = monsters.size() - 1; i >= 0; i--) {
            MobSpawnSettings.SpawnerData data = monsters.get(i);
            if (data.type == EntityType.CREEPER) {
                if (targetWeight <= 0) {
                    monsters.remove(i);
                } else {
                    int minCount = Math.min(data.minCount, maxPack);
                    int maxCount = Math.min(data.maxCount, maxPack);
                    monsters.set(i, new MobSpawnSettings.SpawnerData(
                            EntityType.CREEPER,
                            targetWeight,
                            Math.max(1, minCount),
                            Math.max(1, maxCount)
                    ));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (!(event.getWorld() instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = (ServerLevel) event.getWorld();
        SpawnPolicy policy = RareCreeperRuntime.getSpawnPolicy();

        if (event.getEntity().getType().getCategory() == MobCategory.MONSTER
                && event.getSpawnReason() == MobSpawnType.NATURAL) {
            if (!policy.shouldRunHostileSpawnCycle(level.getGameTime())) {
                RareCreeperRuntime.getStats().recordHostileCycleSkipped();
                event.setResult(Event.Result.DENY);
                return;
            }
            double distSq = nearestPlayerDistSq(level, event.getX(), event.getY(), event.getZ());
            if (distSq >= 0.0 && !policy.shouldAllowHostileDistance(distSq)) {
                event.setResult(Event.Result.DENY);
                return;
            }
        }

        if (event.getEntity().getType() != EntityType.CREEPER) {
            return;
        }

        SpawnKind kind = mapSpawnKind(event.getSpawnReason());
        String dimId = level.dimension().location().toString();
        CreeperTracker tracker = RareCreeperRuntime.getTracker();
        resyncIfNeeded(level, dimId, tracker);

        int activeCreepers = tracker.getCount(dimId);
        int playerCount = level.players().size();
        double distSq = nearestPlayerDistSq(level, event.getX(), event.getY(), event.getZ());

        boolean allowed = policy.shouldAllowCreeperSpawn(
                kind,
                activeCreepers,
                playerCount,
                distSq,
                () -> ThreadLocalRandom.current().nextDouble()
        );
        if (!allowed) {
            RareCreeperRuntime.getStats().recordCreeperDenied();
            event.setResult(Event.Result.DENY);
            if (RareCreeperRuntime.getConfig().debugLogging()) {
                RareCreeperForge.LOGGER.info(
                        "Denied Creeper spawn check in {} (kind={}, active={}, players={})",
                        dimId, kind, activeCreepers, playerCount
                );
            }
        } else {
            RareCreeperRuntime.getStats().recordCreeperAllowed();
        }
    }

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!event.getWorld().isClientSide()
                && event.getEntity() instanceof Creeper
                && event.getWorld() instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) event.getWorld();
            RareCreeperRuntime.getTracker().onCreeperAdded(serverLevel.dimension().location().toString());
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveWorld(EntityLeaveWorldEvent event) {
        if (!event.getWorld().isClientSide()
                && event.getEntity() instanceof Creeper
                && event.getWorld() instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) event.getWorld();
            RareCreeperRuntime.getTracker().onCreeperRemoved(serverLevel.dimension().location().toString());
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.world instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) event.world;
            String dimId = serverLevel.dimension().location().toString();
            CreeperTracker tracker = RareCreeperRuntime.getTracker();
            if (tracker.needsResync(dimId, serverLevel.getGameTime())) {
                syncTracker(serverLevel, dimId, tracker);
            }
        }
    }

    @SubscribeEvent
    public static void onExplosionStart(ExplosionEvent.Start event) {
        Explosion explosion = event.getExplosion();
        if (!(explosion.getSourceMob() instanceof Creeper)) {
            return;
        }
        ExplosionPolicy policy = RareCreeperRuntime.getExplosionPolicy();
        if (policy.shouldPreventBlockDestruction()) {
            explosion.blockInteraction = Explosion.BlockInteraction.NONE;
            RareCreeperRuntime.getStats().recordExplosionProtected();
        }
        explosion.radius = policy.scaleRadius(explosion.radius);
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getSourceMob() instanceof Creeper
                && RareCreeperRuntime.getExplosionPolicy().shouldPreventBlockDestruction()) {
            event.getAffectedBlocks().clear();
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("rarecreeper")
                        .then(Commands.literal("status").executes(ctx -> {
                            ServerLevel level = ctx.getSource().getLevel();
                            String dimId = level.dimension().location().toString();
                            syncTracker(level, dimId, RareCreeperRuntime.getTracker());
                            ctx.getSource().sendSuccess(
                                    new TextComponent(RareCreeperRuntime.formatStatus(dimId)),
                                    false
                            );
                            return 1;
                        }))
        );
    }

    private static SpawnKind mapSpawnKind(MobSpawnType spawnType) {
        switch (spawnType) {
            case NATURAL:
                return SpawnKind.NATURAL;
            case SPAWNER:
                return SpawnKind.SPAWNER;
            case STRUCTURE:
                return SpawnKind.STRUCTURE;
            default:
                return SpawnKind.DIRECT_OR_OTHER;
        }
    }

    private static double nearestPlayerDistSq(ServerLevel level, double x, double y, double z) {
        Player nearest = level.getNearestPlayer(x, y, z, -1.0, false);
        if (nearest == null) {
            return -1.0;
        }
        return nearest.distanceToSqr(x, y, z);
    }

    private static void resyncIfNeeded(ServerLevel level, String dimId, CreeperTracker tracker) {
        if (tracker.needsResync(dimId, level.getGameTime())) {
            syncTracker(level, dimId, tracker);
        }
    }

    private static void syncTracker(ServerLevel level, String dimId, CreeperTracker tracker) {
        int count = level.getEntities(EntityType.CREEPER, creeper -> true).size();
        tracker.syncCount(dimId, count, level.getGameTime());
    }
}
