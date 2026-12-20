package com.smd.gamestages.commands;

import com.smd.gamestages.common.config.Configuration;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

public class CommandReloadFakePlayers extends CommandBase {
    
    @Override
    public String getName () {
        
        return "reloadfakes";
    }
    
    @Override
    public int getRequiredPermissionLevel () {
        
        return 2;
    }
    
    @Override
    public String getUsage (final ICommandSender sender) {
        
        return "/gamestage reloadfakes";
    }
    
    @Override
    public void execute (final MinecraftServer server, final ICommandSender sender, final String[] args) throws CommandException {
        
        Configuration.readFakePlayersFromDisk();
    }
}
