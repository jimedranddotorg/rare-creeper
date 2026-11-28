package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.fabric.RareCreeperFabric;
import com.jimedrand.rarecreeper.policy.SpawnKind;
import com.jimedrand.rarecreeper.policy.SpawnPolicy;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(World.class)
public abstract class WorldMixin {
    @Shadow
    public boolean isClient;

    @Inject(method = "spawnEntity", at = @At("HEAD"), cancellable = true)
    private void rareCreeper$filterNaturalSpawns(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (this.isClient || !MobSpawnerHelperMixin.rareCreeper$isInNaturalSpawner()) {
            return;
        }
        World self = (World) (Object) this;
        SpawnPolicy policy = RareCreeperRuntime.getSpawnPolicy();
        double distSq = RareCreeperFabric.nearestPlayerDistSq(self, entity.x, entity.y, entity.z);

        if (entity instanceof Monster) {
            if (!policy.shouldRunHostileSpawnCycle(self.getLastUpdateTime())) {
                RareCreeperRuntime.getStats().recordHostileCycleSkipped();
                cir.setReturnValue(false);
                return;
            }
            if (distSq >= 0.0 && !policy.shouldAllowHostileDistance(distSq)) {
                cir.setReturnValue(false);
                return;
            }
        }

        if (!(entity instanceof CreeperEntity)) {
            return;
        }

        RareCreeperFabric.resyncIfNeeded(self);
        String dimId = RareCreeperFabric.dimensionId(self);
        int activeCreepers = RareCreeperRuntime.getTracker().getCount(dimId);
        int playerCount = self.playerEntities.size();

        boolean allowed = policy.shouldAllowCreeperSpawn(
                SpawnKind.NATURAL,
                activeCreepers,
                playerCount,
                distSq,
                () -> ThreadLocalRandom.current().nextDouble()
        );
        if (!allowed) {
            RareCreeperRuntime.getStats().recordCreeperDenied();
            cir.setReturnValue(false);
        } else {
            RareCreeperRuntime.getStats().recordCreeperAllowed();
        }
    }

    @Inject(method = "onEntitySpawned", at = @At("TAIL"))
    private void rareCreeper$onEntitySpawned(Entity entity, CallbackInfo ci) {
        if (!this.isClient && entity instanceof CreeperEntity) {
            RareCreeperRuntime.getTracker().onCreeperAdded(RareCreeperFabric.dimensionId((World) (Object) this));
        }
    }

    @Inject(method = "onEntityRemoved", at = @At("TAIL"))
    private void rareCreeper$onEntityRemoved(Entity entity, CallbackInfo ci) {
        if (!this.isClient && entity instanceof CreeperEntity) {
            RareCreeperRuntime.getTracker().onCreeperRemoved(RareCreeperFabric.dimensionId((World) (Object) this));
        }
    }

    @ModifyVariable(
            method = "createExplosion(Lnet/minecraft/entity/Entity;DDDFZ)Lnet/minecraft/world/explosion/Explosion;",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private float rareCreeper$scaleRadius(float power, Entity entity) {
        if (entity instanceof CreeperEntity) {
            return RareCreeperRuntime.getExplosionPolicy().scaleRadius(power);
        }
        return power;
    }

    @ModifyVariable(
            method = "createExplosion(Lnet/minecraft/entity/Entity;DDDFZ)Lnet/minecraft/world/explosion/Explosion;",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private boolean rareCreeper$preventBlockDestruction(boolean destructive, Entity entity) {
        if (entity instanceof CreeperEntity && RareCreeperRuntime.getExplosionPolicy().shouldPreventBlockDestruction()) {
            RareCreeperRuntime.getStats().recordExplosionProtected();
            return false;
        }
        return destructive;
    }
}
