package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Explosion;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    @Nullable
    private Entity source;

    @ModifyVariable(method = "finalizeExplosion", at = @At("HEAD"), argsOnly = true)
    private boolean rareCreeper$reduceCreeperParticles(boolean spawnParticles) {
        if (this.source instanceof Creeper && RareCreeperRuntime.getExplosionPolicy().shouldReduceParticles()) {
            return false;
        }
        return spawnParticles;
    }
}
