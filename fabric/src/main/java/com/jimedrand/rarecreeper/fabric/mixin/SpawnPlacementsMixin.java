package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.fabric.RareCreeperFabric;
import com.jimedrand.rarecreeper.policy.SpawnKind;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(SpawnPlacements.class)
public abstract class SpawnPlacementsMixin {
    @Inject(method = "checkSpawnRules", at = @At("RETURN"), cancellable = true)
    private static void rareCreeper$filterNonNaturalCreeperPlacements(
            EntityType<?> entityType,
            ServerLevelAccessor levelAccessor,
            MobSpawnType spawnType,
            BlockPos pos,
            Random random,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValueZ() || entityType != EntityType.CREEPER || spawnType == MobSpawnType.NATURAL) {
            return;
        }
        SpawnKind kind;
        switch (spawnType) {
            case SPAWNER:
                kind = SpawnKind.SPAWNER;
                break;
            case STRUCTURE:
                kind = SpawnKind.STRUCTURE;
                break;
            default:
                kind = SpawnKind.DIRECT_OR_OTHER;
                break;
        }

        ServerLevel level = levelAccessor.getLevel();
        RareCreeperFabric.resyncIfNeeded(level);
        String dimId = level.dimension().location().toString();
        int activeCreepers = RareCreeperRuntime.getTracker().getCount(dimId);
        int playerCount = level.players().size();

        boolean allowed = RareCreeperRuntime.getSpawnPolicy().shouldAllowCreeperSpawn(
                kind,
                activeCreepers,
                playerCount,
                -1.0,
                () -> ThreadLocalRandom.current().nextDouble()
        );
        if (!allowed) {
            RareCreeperRuntime.getStats().recordCreeperDenied();
            cir.setReturnValue(false);
        } else if (kind != SpawnKind.DIRECT_OR_OTHER) {
            RareCreeperRuntime.getStats().recordCreeperAllowed();
        }
    }
}
