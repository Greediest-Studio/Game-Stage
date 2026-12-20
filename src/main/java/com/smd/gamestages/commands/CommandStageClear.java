package com.smd.gamestages.commands;

import java.util.List;

import com.smd.gamestages.Stages;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;

public class CommandStageClear extends CommandBase {
    
    @Override
    public String getName () {
        
        return "clear";
    }
    
    @Override
    public int getRequiredPermissionLevel () {
        
        return 2;
    }
    
    @Override
    public String getUsage (ICommandSender sender) {
        
        return "/gamestage clear <player>";
    }
    
    @Override
    public void execute (MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        
        if (args.length == 1) {
            
            final List<EntityPlayerMP> players = getPlayers(server, sender, args[0]);
            
            for (final EntityPlayerMP player : players) {
                
                final int stageCount = Stages.clear(player);
                
                player.sendMessage(new TextComponentTranslation("commands.gamestage.clear.target", stageCount));
                
                if (player != sender) {
                    sender.sendMessage(new TextComponentTranslation("commands.gamestage.clear.sender", stageCount, player.getDisplayNameString()));
                }
            }
        }
        else {
            throw new WrongUsageException(this.getUsage(sender));
        }
    }
    
    @Override
    public boolean isUsernameIndex (String[] args, int index) {
        
        return index == 0;
    }
}
