package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.fabric.RareCreeperFabric;
import com.jimedrand.rarecreeper.policy.SpawnKind;
import com.jimedrand.rarecreeper.policy.SpawnPolicy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Inject(method = "spawnCategoryForChunk", at = @At("HEAD"), cancellable = true)
    private static void rareCreeper$throttleHostileCycle(
            MobCategory category,
            ServerLevel level,
            LevelChunk chunk,
            NaturalSpawner.SpawnPredicate spawnPredicate,
            NaturalSpawner.AfterSpawnCallback afterSpawnCallback,
            CallbackInfo ci
    ) {
        if (category == MobCategory.MONSTER
                && !RareCreeperRuntime.getSpawnPolicy().shouldRunHostileSpawnCycle(level.getGameTime())) {
            RareCreeperRuntime.getStats().recordHostileCycleSkipped();
            ci.cancel();
        }
    }

    @Inject(method = "isValidSpawnPostitionForType", at = @At("HEAD"), cancellable = true)
    private static void rareCreeper$filterHostileAndCreeperSpawns(
            ServerLevel level,
            MobCategory category,
            StructureManager structureManager,
            ChunkGenerator chunkGenerator,
            MobSpawnSettings.SpawnerData spawnerData,
            BlockPos.MutableBlockPos pos,
            double distanceSq,
            CallbackInfoReturnable<Boolean> cir
    ) {
        SpawnPolicy policy = RareCreeperRuntime.getSpawnPolicy();
        if (category == MobCategory.MONSTER && !policy.shouldAllowHostileDistance(distanceSq)) {
            cir.setReturnValue(false);
            return;
        }
        if (spawnerData.type() != EntityTypes.CREEPER) {
            return;
        }

        RareCreeperFabric.resyncIfNeeded(level);
        String dimId = level.dimension().identifier().toString();
        int activeCreepers = RareCreeperRuntime.getTracker().getCount(dimId);
        int playerCount = level.players().size();

        boolean allowed = policy.shouldAllowCreeperSpawn(
                SpawnKind.NATURAL,
                activeCreepers,
                playerCount,
                distanceSq,
                () -> ThreadLocalRandom.current().nextDouble()
        );
        if (!allowed) {
            RareCreeperRuntime.getStats().recordCreeperDenied();
            cir.setReturnValue(false);
        } else {
            RareCreeperRuntime.getStats().recordCreeperAllowed();
        }
    }
}
