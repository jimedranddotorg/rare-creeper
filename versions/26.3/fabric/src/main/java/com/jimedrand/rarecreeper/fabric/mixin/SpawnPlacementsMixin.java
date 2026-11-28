package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.fabric.RareCreeperFabric;
import com.jimedrand.rarecreeper.policy.SpawnKind;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(SpawnPlacements.class)
public abstract class SpawnPlacementsMixin {
    @Inject(method = "checkSpawnRules", at = @At("RETURN"), cancellable = true)
    private static void rareCreeper$filterNonNaturalCreeperPlacements(
            EntityType<?> entityType,
            ServerLevelAccessor levelAccessor,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValueZ() || entityType != EntityTypes.CREEPER || spawnReason == EntitySpawnReason.NATURAL) {
            return;
        }
        SpawnKind kind = switch (spawnReason) {
            case SPAWNER -> SpawnKind.SPAWNER;
            case STRUCTURE -> SpawnKind.STRUCTURE;
            default -> SpawnKind.DIRECT_OR_OTHER;
        };

        ServerLevel level = levelAccessor.getLevel();
        RareCreeperFabric.resyncIfNeeded(level);
        String dimId = level.dimension().identifier().toString();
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
