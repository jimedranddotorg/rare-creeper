package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.entity.MobSpawnerHelper")
public abstract class MobSpawnerHelperMixin {
    @Unique
    private static final ThreadLocal<Boolean> RARE_CREEPER$NATURAL_SPAWNING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    static boolean rareCreeper$isInNaturalSpawner() {
        return Boolean.TRUE.equals(RARE_CREEPER$NATURAL_SPAWNING.get());
    }

    @Inject(method = "tickSpawners", at = @At("HEAD"), cancellable = true)
    private static void rareCreeper$throttleHostileCycle(
            ServerWorld world,
            boolean spawnAnimals,
            boolean spawnMonsters,
            boolean spawnRareAnimals,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (spawnMonsters && !RareCreeperRuntime.getSpawnPolicy().shouldRunHostileSpawnCycle(world.getLastUpdateTime())) {
            RareCreeperRuntime.getStats().recordHostileCycleSkipped();
            cir.setReturnValue(0);
            return;
        }
        RARE_CREEPER$NATURAL_SPAWNING.set(Boolean.TRUE);
    }

    @Inject(method = "tickSpawners", at = @At("RETURN"))
    private static void rareCreeper$clearNaturalSpawningFlag(
            ServerWorld world,
            boolean spawnAnimals,
            boolean spawnMonsters,
            boolean spawnRareAnimals,
            CallbackInfoReturnable<Integer> cir
    ) {
        RARE_CREEPER$NATURAL_SPAWNING.set(Boolean.FALSE);
    }
}
