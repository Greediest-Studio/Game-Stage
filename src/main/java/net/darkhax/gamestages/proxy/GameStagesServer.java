package net.darkhax.gamestages.proxy;

import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.darkhax.gamestages.data.IStageData;
import net.minecraft.entity.player.EntityPlayer;

public class GameStagesServer {

    public void preInit () {
    }

    public void loadComplete () {
    }

    public EntityPlayer getClientPlayer () {

        return null;
    }

    public void syncClientStages (String[] stages) {

        // Only the client proxy handles incoming stage data.
    }
    
    public IStageData getPlayerData (EntityPlayer player) {
        
        // On server, do basic lookup on player data map.
        return GameStageSaveHandler.getPlayerData(player.getPersistentID());
    }
}
