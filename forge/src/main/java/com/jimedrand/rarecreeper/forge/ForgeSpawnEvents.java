package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.policy.CreeperTracker;
import com.jimedrand.rarecreeper.policy.ExplosionPolicy;
import com.jimedrand.rarecreeper.policy.SpawnKind;
import com.jimedrand.rarecreeper.policy.SpawnPolicy;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.ExplosionEvent;

import java.util.concurrent.ThreadLocalRandom;

public final class ForgeSpawnEvents {
    @SubscribeEvent
    public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        World world = event.world;
        if (world.isRemote) {
            return;
        }
        SpawnPolicy policy = RareCreeperRuntime.getSpawnPolicy();

        if (event.entityLiving instanceof IMob) {
            if (!policy.shouldRunHostileSpawnCycle(world.getTotalWorldTime())) {
                RareCreeperRuntime.getStats().recordHostileCycleSkipped();
                event.setResult(Event.Result.DENY);
                return;
            }
            double distSq = nearestPlayerDistSq(world, event.x, event.y, event.z);
            if (distSq >= 0.0 && !policy.shouldAllowHostileDistance(distSq)) {
                event.setResult(Event.Result.DENY);
                return;
            }
        }

        if (!(event.entityLiving instanceof EntityCreeper)) {
            return;
        }

        String dimId = Integer.toString(world.provider.dimensionId);
        CreeperTracker tracker = RareCreeperRuntime.getTracker();
        resyncIfNeeded(world, dimId, tracker);

        int activeCreepers = tracker.getCount(dimId);
        int playerCount = world.playerEntities.size();
        double distSq = nearestPlayerDistSq(world, event.x, event.y, event.z);

        boolean allowed = policy.shouldAllowCreeperSpawn(
                SpawnKind.NATURAL,
                activeCreepers,
                playerCount,
                distSq,
                () -> ThreadLocalRandom.current().nextDouble()
        );
        if (!allowed) {
            RareCreeperRuntime.getStats().recordCreeperDenied();
            event.setResult(Event.Result.DENY);
            if (RareCreeperRuntime.getConfig().debugLogging() && RareCreeperForge.logger != null) {
                RareCreeperForge.logger.info(
                        "Denied Creeper spawn check in dim {} (active={}, players={})",
                        dimId, activeCreepers, playerCount
                );
            }
        } else {
            RareCreeperRuntime.getStats().recordCreeperAllowed();
        }
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!event.world.isRemote && event.entity instanceof EntityCreeper) {
            RareCreeperRuntime.getTracker().onCreeperAdded(
                    Integer.toString(event.world.provider.dimensionId)
            );
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.world.isRemote) {
            String dimId = Integer.toString(event.world.provider.dimensionId);
            CreeperTracker tracker = RareCreeperRuntime.getTracker();
            if (tracker.needsResync(dimId, event.world.getTotalWorldTime())) {
                syncTracker(event.world, dimId, tracker);
            }
        }
    }

    @SubscribeEvent
    public void onExplosionStart(ExplosionEvent.Start event) {
        Explosion explosion = event.explosion;
        if (!(explosion.getExplosivePlacedBy() instanceof EntityCreeper)) {
            return;
        }
        ExplosionPolicy policy = RareCreeperRuntime.getExplosionPolicy();
        if (policy.shouldPreventBlockDestruction()) {
            explosion.isSmoking = false;
            RareCreeperRuntime.getStats().recordExplosionProtected();
        }
        explosion.explosionSize = policy.scaleRadius(explosion.explosionSize);
    }

    @SubscribeEvent
    public void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.explosion.getExplosivePlacedBy() instanceof EntityCreeper
                && RareCreeperRuntime.getExplosionPolicy().shouldPreventBlockDestruction()) {
            event.getAffectedBlocks().clear();
        }
    }

    public static void syncTracker(World world, String dimId, CreeperTracker tracker) {
        int count = 0;
        for (Object obj : world.loadedEntityList) {
            if (obj instanceof EntityCreeper) {
                count++;
            }
        }
        tracker.syncCount(dimId, count, world.getTotalWorldTime());
    }

    private static void resyncIfNeeded(World world, String dimId, CreeperTracker tracker) {
        if (tracker.needsResync(dimId, world.getTotalWorldTime())) {
            syncTracker(world, dimId, tracker);
        }
    }

    private static double nearestPlayerDistSq(World world, double x, double y, double z) {
        double best = -1.0;
        for (Object obj : world.playerEntities) {
            if (obj instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) obj;
                double distSq = player.getDistanceSq(x, y, z);
                if (best < 0.0 || distSq < best) {
                    best = distSq;
                }
            }
        }
        return best;
    }
}
