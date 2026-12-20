package com.smd.gamestages.commands;

import com.smd.gamestages.Stages;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

public class CommandStageInfo extends CommandBase {
    
    @Override
    public String getName () {
        
        return "info";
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
    public String getUsage (ICommandSender sender) {
        
        return "/gamestage info [player]";
    }
    
    @Override
    public void execute (MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        
        final EntityPlayer target = args.length == 1 ? getPlayer(server, sender, args[0]) : sender instanceof EntityPlayer ? (EntityPlayer) sender : null;
        
        if (target != null) {
            
            final String stages = getStages(target);
            
            if (!stages.isEmpty()) {
                
                sender.sendMessage(new TextComponentString(stages));
            }
            
            else {
                
                sender.sendMessage(new TextComponentTranslation("commands.gamestage.info.empty"));
            }
        }
        
        else {
            
            sender.sendMessage(new TextComponentTranslation("commands.gamestage.info.noplayer"));
        }
    }
    
    private static String getStages (EntityPlayer player) {
        
        return String.join(", ", Stages.get(player));
    }
}
