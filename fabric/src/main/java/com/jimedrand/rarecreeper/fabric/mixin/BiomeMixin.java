package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Biome.class)
public abstract class BiomeMixin {
    @Inject(method = "getSpawnEntries", at = @At("RETURN"))
    private void rareCreeper$adjustCreeperSpawnEntries(
            EntityCategory category,
            CallbackInfoReturnable<List<SpawnEntry>> cir
    ) {
        if (category != EntityCategory.MONSTER) {
            return;
        }
        List<SpawnEntry> entries = cir.getReturnValue();
        if (entries == null || entries.isEmpty()) {
            return;
        }
        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();

        for (int i = entries.size() - 1; i >= 0; i--) {
            SpawnEntry entry = entries.get(i);
            if (entry.type == CreeperEntity.class) {
                if (targetWeight <= 0) {
                    entries.remove(i);
                } else {
                    entry.weight = targetWeight;
                    entry.minGroupSize = Math.max(1, Math.min(entry.minGroupSize, maxPack));
                    entry.maxGroupSize = Math.max(entry.minGroupSize, Math.min(entry.maxGroupSize, maxPack));
                }
            }
        }
    }
}
