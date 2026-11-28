package com.jimedrand.rarecreeper.forge;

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
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.level.ExplosionEvent;

import java.util.concurrent.ThreadLocalRandom;

public final class ForgeSpawnEvents {
    private ForgeSpawnEvents() {
    }

    public static void register() {
        MobSpawnEvent.SpawnPlacementCheck.BUS.addListener(ForgeSpawnEvents::onSpawnPlacementCheck);
        MobSpawnEvent.PositionCheck.BUS.addListener(ForgeSpawnEvents::onPositionCheck);
        EntityJoinLevelEvent.BUS.addListener(ForgeSpawnEvents::onEntityJoinLevel);
        EntityLeaveLevelEvent.BUS.addListener(ForgeSpawnEvents::onEntityLeaveLevel);
        TickEvent.LevelTickEvent.Post.BUS.addListener(ForgeSpawnEvents::onLevelTick);
        ExplosionEvent.Start.BUS.addListener(ForgeSpawnEvents::onExplosionStart);
        ExplosionEvent.Detonate.BUS.addListener(ForgeSpawnEvents::onExplosionDetonate);
        RegisterCommandsEvent.BUS.addListener(ForgeSpawnEvents::onRegisterCommands);
    }

    private static void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        ServerLevel level = event.getLevel().getLevel();
        SpawnPolicy policy = RareCreeperRuntime.getSpawnPolicy();

        if (event.getEntityType().getCategory() == MobCategory.MONSTER
                && event.getSpawnReason() == EntitySpawnReason.NATURAL) {
            if (!policy.shouldRunHostileSpawnCycle(level.getGameTime())) {
                RareCreeperRuntime.getStats().recordHostileCycleSkipped();
                event.setResult(Result.DENY);
                return;
            }
            double distSq = nearestPlayerDistSq(level, event.getPos());
            if (distSq >= 0.0 && !policy.shouldAllowHostileDistance(distSq)) {
                event.setResult(Result.DENY);
                return;
            }
        }

        if (event.getEntityType() != EntityTypes.CREEPER || !event.getDefaultResult()) {
            return;
        }

        SpawnKind kind = mapSpawnKind(event.getSpawnReason());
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
            event.setResult(Result.DENY);
            if (RareCreeperRuntime.getConfig().debugLogging()) {
                RareCreeperForge.LOGGER.info(
                        "Denied Creeper placement check in {} (kind={}, active={}, players={})",
                        dimId, kind, activeCreepers, playerCount
                );
            }
        } else {
            RareCreeperRuntime.getStats().recordCreeperAllowed();
        }
    }

    private static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getEntity().getType() != EntityTypes.CREEPER) {
            return;
        }
        SpawnKind kind = mapSpawnKind(event.getSpawnReason());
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
            event.setResult(Result.DENY);
            RareCreeperRuntime.getStats().recordCreeperDenied();
        }
    }

    private static boolean onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Creeper && event.getLevel() instanceof ServerLevel serverLevel) {
            RareCreeperRuntime.getTracker().onCreeperAdded(serverLevel.dimension().identifier().toString());
        }
        return false;
    }

    private static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Creeper && event.getLevel() instanceof ServerLevel serverLevel) {
            RareCreeperRuntime.getTracker().onCreeperRemoved(serverLevel.dimension().identifier().toString());
        }
    }

    private static void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (event.level() instanceof ServerLevel serverLevel) {
            String dimId = serverLevel.dimension().identifier().toString();
            CreeperTracker tracker = RareCreeperRuntime.getTracker();
            if (tracker.needsResync(dimId, serverLevel.getGameTime())) {
                syncTracker(serverLevel, dimId, tracker);
            }
        }
    }

    private static boolean onExplosionStart(ExplosionEvent.Start event) {
        if (!(event.getExplosion() instanceof ServerExplosion explosion)
                || !(explosion.getDirectSourceEntity() instanceof Creeper)) {
            return false;
        }
        ExplosionPolicy policy = RareCreeperRuntime.getExplosionPolicy();
        if (policy.shouldPreventBlockDestruction()) {
            explosion.blockInteraction = Explosion.BlockInteraction.KEEP;
            RareCreeperRuntime.getStats().recordExplosionProtected();
        }
        explosion.radius = policy.scaleRadius(explosion.radius);
        return false;
    }

    private static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof Creeper
                && RareCreeperRuntime.getExplosionPolicy().shouldPreventBlockDestruction()) {
            event.getAffectedBlocks().clear();
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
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
