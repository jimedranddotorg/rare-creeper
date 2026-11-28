package com.jimedrand.rarecreeper.fabric;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.world.World;

public final class RareCreeperLegacyCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "rarecreeper";
    }

    @Override
    public String getUsageTranslationKey(CommandSource source) {
        return "/rarecreeper <status|reload>";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public void method_3279(MinecraftServer server, CommandSource source, String[] args) {
        if (args.length > 0 && "reload".equalsIgnoreCase(args[0])) {
            if (!source.canUseCommand(2, getCommandName())) {
                source.sendMessage(new LiteralText("[Rare Creeper] Permission denied."));
                return;
            }
            RareCreeperFabric.loadConfig();
            source.sendMessage(new LiteralText("[Rare Creeper] Reloaded config from disk."));
            return;
        }
        World world = source.getWorld();
        String dimId = RareCreeperFabric.dimensionId(world);
        RareCreeperFabric.syncTracker(world, dimId, RareCreeperRuntime.getTracker());
        source.sendMessage(new LiteralText(RareCreeperRuntime.formatStatus(dimId)));
    }
}
