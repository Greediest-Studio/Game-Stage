package com.smd.gamestages.commands;

import com.smd.gamestages.GameStages;
import com.smd.gamestages.Stages;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class CommandBatchStages extends CommandBase {
    private static final String[] COMMANDS = {
            "stages",
            "giveAll",
            "removeAll"
    };

    private final Supplier<? extends Collection<String>> declaredStages;

    public CommandBatchStages(Supplier<? extends Collection<String>> declaredStages) {
        this.declaredStages = declaredStages;
    }

    @Override
    @Nonnull
    public String getName() {
        return "zenstages";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    @Nonnull
    public String getUsage(@Nonnull ICommandSender sender) {
        return "/zenstages <action> [arguments...]";
    }

    @Override
    @Nonnull
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos blockPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, COMMANDS);
        }

        return Collections.emptyList();
    }

    @Override
    public void execute(@Nonnull MinecraftServer server, @Nonnull ICommandSender sender, @Nonnull String[] args) {
        if (args.length == 0) {
            sender.sendMessage(new TextComponentString("§cNot enough arguments."));
        } else {
            String identifier = args[0];
            Collection<String> stages = declaredStages.get();

            try {
                EntityPlayerMP playerMP = getCommandSenderAsPlayer(sender);
                switch (identifier.toLowerCase()) {
                    case "giveall":
                        Stages.update(playerMP, stages, true);

                        sender.sendMessage(new TextComponentTranslation("commands.zenstages.giveAll.success", Integer.toString(stages.size()), sender.getName()));
                        break;
                    case "removeall":
                        Stages.update(playerMP, stages, false);

                        sender.sendMessage(new TextComponentTranslation("commands.zenstages.removeAll.success", Integer.toString(stages.size()), sender.getName()));
                        break;
                    case "stages":
                        sender.sendMessage(new TextComponentTranslation("commands.zenstages.stages.success", stages.toString()));
                        break;
                    default:
                        throw new CommandException("Invalid Option!");
                }
            } catch (Exception err) {
                GameStages.LOGGER.error(String.format("Failed to give all stages to player%s", sender.getName()), err);
            }
        }
    }
}
