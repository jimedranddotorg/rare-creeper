package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.fabric.RareCreeperLegacyCommand;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.CommandRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandManager.class)
public abstract class CommandManagerMixin extends CommandRegistry {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void rareCreeper$registerCommand(MinecraftServer server, CallbackInfo ci) {
        this.registerCommand(new RareCreeperLegacyCommand());
    }
}
