package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public final class RareCreeperCommand extends CommandBase {
    @Override
    public String getName() {
        return "rarecreeper";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/rarecreeper <status|reload>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length > 0 && "reload".equalsIgnoreCase(args[0])) {
            if (!sender.canUseCommand(2, getName())) {
                sender.sendMessage(new TextComponentString("[Rare Creeper] Permission denied."));
                return;
            }
            ForgeConfigBridge.reload();
            sender.sendMessage(new TextComponentString("[Rare Creeper] Reloaded config from disk."));
            return;
        }
        World world = sender.getEntityWorld();
        String dimId = Integer.toString(world.provider.getDimension());
        ForgeSpawnEvents.syncTracker(world, dimId, RareCreeperRuntime.getTracker());
        sender.sendMessage(new TextComponentString(RareCreeperRuntime.formatStatus(dimId)));
    }
}
