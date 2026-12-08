package net.darkhax.gamestages.proxy;

import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.darkhax.gamestages.data.IStageData;
import net.darkhax.gamestages.data.StageData;
import net.darkhax.gamestages.event.StagesSyncedEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GameStagesClient extends GameStagesServer {

    @Override
    public EntityPlayer getClientPlayer () {

        return Minecraft.getMinecraft().player;
    }

    @Override
    public void syncClientStages (String[] stages) {

        Minecraft.getMinecraft().addScheduledTask( () -> {

            GameStageSaveHandler.clientData = new StageData();

            for (final String stage : stages) {
                GameStageSaveHandler.clientData.addStage(stage);
            }

            MinecraftForge.EVENT_BUS.post(new StagesSyncedEvent(GameStageSaveHandler.clientData, Minecraft.getMinecraft().player));
        });
    }
    
    @Override
    public IStageData getPlayerData (EntityPlayer player) {
        
        final EntityPlayerSP clientPlayer = Minecraft.getMinecraft().player;
        
        if (clientPlayer != null && clientPlayer.getUniqueID().equals(player.getUniqueID()) && GameStageSaveHandler.clientData != null) {
            
            return GameStageSaveHandler.clientData;
        }
        
        // A client can not have stage data for other players at this time.
        return GameStageSaveHandler.EMPTY_STAGE_DATA;
    }
}
