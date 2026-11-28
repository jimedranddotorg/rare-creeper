package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "add", at = @At("TAIL"))
    private void rareCreeper$onCreeperAdded(Entity entity, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (entity instanceof Creeper && !self.isClientSide) {
            RareCreeperRuntime.getTracker().onCreeperAdded(self.dimension().location().toString());
        }
    }

    @Inject(method = "onEntityRemoved", at = @At("TAIL"))
    private void rareCreeper$onCreeperRemoved(Entity entity, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (entity instanceof Creeper && !self.isClientSide) {
            RareCreeperRuntime.getTracker().onCreeperRemoved(self.dimension().location().toString());
        }
    }
}
