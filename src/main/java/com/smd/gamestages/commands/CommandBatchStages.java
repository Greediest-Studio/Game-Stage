package com.smd.gamestages.commands;

import com.smd.gamestages.StageRegistry;
import com.smd.gamestages.Stages;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;

final class CommandBatchStages extends CommandBase {
    private final String action;

    CommandBatchStages(String action) {
        this.action = action;
    }

    @Override
    public String getName() {
        return action;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/gamestage " + action;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 0) throw new WrongUsageException(getUsage(sender));
        Set<String> stages = StageRegistry.getStages();
        if ("list".equals(action)) {
            sender.sendMessage(new TextComponentTranslation("commands.gamestage.list.success", stages.toString()));
            return;
        }
        Stages.update(getCommandSenderAsPlayer(sender), stages, "giveAll".equals(action));
        sender.sendMessage(new TextComponentTranslation("commands.gamestage." + action + ".success",
                Integer.toString(stages.size()), sender.getName()));
    }
}
