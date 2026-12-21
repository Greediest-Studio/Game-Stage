package com.smd.gamestages.commands;

import java.util.stream.Collectors;

import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.server.command.CommandTreeBase;

public class CommandStageTree extends CommandTreeBase {
    
    public CommandStageTree () {
        
        this.addSubcommand(new CommandAddStage("add", false));
        this.addSubcommand(new CommandAddStage("silentadd", true));
        this.addSubcommand(new CommandRemoveStage("remove", false));
        this.addSubcommand(new CommandRemoveStage("silentremove", true));
        this.addSubcommand(new CommandStageInfo());
        this.addSubcommand(new CommandCheckStage());
        this.addSubcommand(new CommandStageClear());
        this.addSubcommand(new CommandBatchStages("list"));
        this.addSubcommand(new CommandBatchStages("giveAll"));
        this.addSubcommand(new CommandBatchStages("removeAll"));
    }
    
    @Override
    public int getRequiredPermissionLevel () {
        
        return 0;
    }

    @Override
    public boolean checkPermission (MinecraftServer server, ICommandSender sender) {

        return this.getRequiredPermissionLevel() <= 0 || super.checkPermission(server, sender);
    }

    @Override
    public void execute (MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {

        if (args.length == 0) {
            sender.sendMessage(new TextComponentString(this.getSubCommands().stream().map(command -> command.getUsage(sender)).collect(Collectors.joining("\n"))));
        }
        else {
            super.execute(server, sender, args);
        }
    }
    
    @Override
    public String getName () {
        
        return "gamestage";
    }
    
    @Override
    public String getUsage (ICommandSender sender) {
        
        return "/gamestage";
    }
}
