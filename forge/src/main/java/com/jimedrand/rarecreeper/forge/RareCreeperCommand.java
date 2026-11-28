package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

public final class RareCreeperCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "rarecreeper";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/rarecreeper <status|reload>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length > 0 && "reload".equalsIgnoreCase(args[0])) {
            if (!sender.canCommandSenderUseCommand(2, getCommandName())) {
                sender.addChatMessage(new ChatComponentText("[Rare Creeper] Permission denied."));
                return;
            }
            ForgeConfigBridge.reload();
            sender.addChatMessage(new ChatComponentText("[Rare Creeper] Reloaded config from disk."));
            return;
        }
        World world = sender.getEntityWorld();
        String dimId = Integer.toString(world.provider.dimensionId);
        ForgeSpawnEvents.syncTracker(world, dimId, RareCreeperRuntime.getTracker());
        sender.addChatMessage(new ChatComponentText(RareCreeperRuntime.formatStatus(dimId)));
    }
}
