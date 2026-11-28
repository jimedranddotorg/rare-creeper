package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    private Entity causingEntity;

    @Shadow
    @Final
    private List<?> affectedBlocks;

    @Inject(method = "affectWorld", at = @At("HEAD"))
    private void rareCreeper$clearAffectedBlocks(boolean spawnParticles, CallbackInfo ci) {
        if (this.causingEntity instanceof CreeperEntity
                && RareCreeperRuntime.getExplosionPolicy().shouldPreventBlockDestruction()) {
            this.affectedBlocks.clear();
        }
    }

    @ModifyVariable(method = "affectWorld", at = @At("HEAD"), argsOnly = true)
    private boolean rareCreeper$reduceCreeperParticles(boolean spawnParticles) {
        if (this.causingEntity instanceof CreeperEntity
                && RareCreeperRuntime.getExplosionPolicy().shouldReduceParticles()) {
            return false;
        }
        return spawnParticles;
    }
}
