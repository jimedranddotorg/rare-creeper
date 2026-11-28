package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Mixin(MobSpawnSettings.class)
public abstract class MobSpawnSettingsMixin {
    @ModifyArg(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/ImmutableMap;copyOf(Ljava/util/Map;)Lcom/google/common/collect/ImmutableMap;",
                    ordinal = 0
            ),
            index = 0
    )
    private Map<MobCategory, WeightedRandomList<MobSpawnSettings.SpawnerData>> rareCreeper$rewriteSpawnerWeights(
            Map<MobCategory, WeightedRandomList<MobSpawnSettings.SpawnerData>> spawners
    ) {
        WeightedRandomList<MobSpawnSettings.SpawnerData> monsters = spawners.get(MobCategory.MONSTER);
        if (monsters == null || monsters.isEmpty()) {
            return spawners;
        }

        List<MobSpawnSettings.SpawnerData> original = monsters.unwrap();
        boolean hasCreeper = false;
        for (MobSpawnSettings.SpawnerData entry : original) {
            if (entry.type == EntityType.CREEPER) {
                hasCreeper = true;
                break;
            }
        }
        if (!hasCreeper) {
            return spawners;
        }

        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();

        List<MobSpawnSettings.SpawnerData> updated = new ArrayList<>(original.size());
        for (MobSpawnSettings.SpawnerData entry : original) {
            if (entry.type != EntityType.CREEPER) {
                updated.add(entry);
            } else if (targetWeight > 0) {
                int minCount = Math.max(1, Math.min(entry.minCount, maxPack));
                int maxCount = Math.max(1, Math.min(entry.maxCount, maxPack));
                updated.add(new MobSpawnSettings.SpawnerData(EntityType.CREEPER, targetWeight, minCount, maxCount));
            }
        }

        EnumMap<MobCategory, WeightedRandomList<MobSpawnSettings.SpawnerData>> copy = new EnumMap<>(MobCategory.class);
        copy.putAll(spawners);
        copy.put(MobCategory.MONSTER, WeightedRandomList.create(updated));
        return copy;
    }
}
