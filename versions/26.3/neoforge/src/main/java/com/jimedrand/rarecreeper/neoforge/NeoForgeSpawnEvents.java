package com.jimedrand.rarecreeper.neoforge;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import com.jimedrand.rarecreeper.policy.CreeperTracker;
import com.jimedrand.rarecreeper.policy.ExplosionPolicy;
import com.jimedrand.rarecreeper.policy.SpawnKind;
import com.jimedrand.rarecreeper.policy.SpawnPolicy;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.concurrent.ThreadLocalRandom;

public final class NeoForgeSpawnEvents {
    private NeoForgeSpawnEvents() {
    }

    @SubscribeEvent
    public static void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        ServerLevel level = event.getLevel().getLevel();
        SpawnPolicy policy = RareCreeperRuntime.getSpawnPolicy();

        if (event.getEntityType().getCategory() == MobCategory.MONSTER
                && event.getSpawnType() == EntitySpawnReason.NATURAL) {
            if (!policy.shouldRunHostileSpawnCycle(level.getGameTime())) {
                RareCreeperRuntime.getStats().recordHostileCycleSkipped();
                event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
                return;
            }
            double distSq = nearestPlayerDistSq(level, event.getPos());
            if (distSq >= 0.0 && !policy.shouldAllowHostileDistance(distSq)) {
                event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
                return;
            }
        }

        if (event.getEntityType() != EntityTypes.CREEPER || !event.getDefaultResult()) {
            return;
        }

        SpawnKind kind = mapSpawnKind(event.getSpawnType());
        String dimId = level.dimension().identifier().toString();
        CreeperTracker tracker = RareCreeperRuntime.getTracker();
        resyncIfNeeded(level, dimId, tracker);

        int activeCreepers = tracker.getCount(dimId);
        int playerCount = level.players().size();
        double distSq = nearestPlayerDistSq(level, event.getPos());

        boolean allowed = policy.shouldAllowCreeperSpawn(
                kind,
                activeCreepers,
                playerCount,
                distSq,
                () -> ThreadLocalRandom.current().nextDouble()
        );
        if (!allowed) {
            RareCreeperRuntime.getStats().recordCreeperDenied();
            event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
            if (RareCreeperRuntime.getConfig().debugLogging()) {
                RareCreeperNeoForge.LOGGER.info(
                        "Denied Creeper placement check in {} (kind={}, active={}, players={})",
                        dimId, kind, activeCreepers, playerCount
                );
            }
        } else {
            RareCreeperRuntime.getStats().recordCreeperAllowed();
        }
    }

    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getEntity().getType() != EntityTypes.CREEPER) {
            return;
        }
        SpawnKind kind = mapSpawnKind(event.getSpawnType());
        if (!RareCreeperRuntime.getSpawnPolicy().shouldThrottleSpawnKind(kind)) {
            return;
        }

        ServerLevel level = event.getLevel().getLevel();
        String dimId = level.dimension().identifier().toString();
        CreeperTracker tracker = RareCreeperRuntime.getTracker();
        resyncIfNeeded(level, dimId, tracker);

        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int maxPerPlayer = config.maxActiveCreepersPerPlayer();
        boolean capHit = maxPerPlayer >= 0 && tracker.getCount(dimId) >= maxPerPlayer * Math.max(1, level.players().size());
        boolean disabled = (kind == SpawnKind.NATURAL && config.biomeSpawnWeight() <= 0)
                || config.additionalSpawnPassChance() <= 0.0;

        if (capHit || disabled) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
            RareCreeperRuntime.getStats().recordCreeperDenied();
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Creeper && event.getLevel() instanceof ServerLevel serverLevel) {
            RareCreeperRuntime.getTracker().onCreeperAdded(serverLevel.dimension().identifier().toString());
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Creeper && event.getLevel() instanceof ServerLevel serverLevel) {
            RareCreeperRuntime.getTracker().onCreeperRemoved(serverLevel.dimension().identifier().toString());
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            String dimId = serverLevel.dimension().identifier().toString();
            CreeperTracker tracker = RareCreeperRuntime.getTracker();
            if (tracker.needsResync(dimId, serverLevel.getGameTime())) {
                syncTracker(serverLevel, dimId, tracker);
            }
        }
    }

    @SubscribeEvent
    public static void onExplosionStart(ExplosionEvent.Start event) {
        ServerExplosion explosion = event.getExplosion();
        if (!(explosion.getDirectSourceEntity() instanceof Creeper)) {
            return;
        }
        ExplosionPolicy policy = RareCreeperRuntime.getExplosionPolicy();
        if (policy.shouldPreventBlockDestruction()) {
            explosion.blockInteraction = Explosion.BlockInteraction.KEEP;
            RareCreeperRuntime.getStats().recordExplosionProtected();
        }
        explosion.radius = policy.scaleRadius(explosion.radius);
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof Creeper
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
                            String dimId = level.dimension().identifier().toString();
                            syncTracker(level, dimId, RareCreeperRuntime.getTracker());
                            ctx.getSource().sendSuccess(
                                    () -> Component.literal(RareCreeperRuntime.formatStatus(dimId)),
                                    false
                            );
                            return 1;
                        }))
        );
    }

    private static SpawnKind mapSpawnKind(EntitySpawnReason reason) {
        return switch (reason) {
            case NATURAL -> SpawnKind.NATURAL;
            case SPAWNER -> SpawnKind.SPAWNER;
            case STRUCTURE -> SpawnKind.STRUCTURE;
            default -> SpawnKind.DIRECT_OR_OTHER;
        };
    }

    private static double nearestPlayerDistSq(ServerLevel level, BlockPos pos) {
        Player nearest = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, -1.0, false);
        if (nearest == null) {
            return -1.0;
        }
        return nearest.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    private static void resyncIfNeeded(ServerLevel level, String dimId, CreeperTracker tracker) {
        if (tracker.needsResync(dimId, level.getGameTime())) {
            syncTracker(level, dimId, tracker);
        }
    }

    private static void syncTracker(ServerLevel level, String dimId, CreeperTracker tracker) {
        int count = level.getEntities(EntityTypes.CREEPER, creeper -> true).size();
        tracker.syncCount(dimId, count, level.getGameTime());
    }
}
