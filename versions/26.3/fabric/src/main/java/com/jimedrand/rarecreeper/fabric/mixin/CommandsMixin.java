package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.fabric.RareCreeperFabric;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow
    @Final
    private CommandDispatcher<CommandSourceStack> dispatcher;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rareCreeper$registerCommand(
            Commands.CommandSelection selection,
            CommandBuildContext context,
            CallbackInfo ci
    ) {
        this.dispatcher.register(
                Commands.literal("rarecreeper")
                        .then(Commands.literal("status").executes(ctx -> {
                            ServerLevel level = ctx.getSource().getLevel();
                            String dimId = level.dimension().identifier().toString();
                            RareCreeperFabric.syncTracker(level, dimId, RareCreeperRuntime.getTracker());
                            ctx.getSource().sendSuccess(
                                    () -> Component.literal(RareCreeperRuntime.formatStatus(dimId)),
                                    false
                            );
                            return 1;
                        }))
                        .then(Commands.literal("reload")
                                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                .executes(ctx -> {
                                    RareCreeperFabric.loadConfig();
                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal("[Rare Creeper] Reloaded config from disk."),
                                            true
                                    );
                                    return 1;
                                }))
        );
    }
}
