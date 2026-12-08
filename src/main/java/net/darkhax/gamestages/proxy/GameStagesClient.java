package net.darkhax.gamestages.proxy;

import net.darkhax.gamestages.Tags;
import net.darkhax.gamestages.addons.itemstages.compat.jei.PluginItemStages;
import net.darkhax.gamestages.addons.orestages.OreStagesClient;
import net.darkhax.gamestages.addons.tieredtooltips.TieredTooltipsClient;
import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.darkhax.gamestages.data.IStageData;
import net.darkhax.gamestages.data.StageData;
import net.darkhax.gamestages.event.StagesSyncedEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GameStagesClient extends GameStagesServer {

    @Override
    public void preInit () {

        ModelBakery.registerItemVariants(Items.AIR, new ModelResourceLocation(Tags.MOD_ID + ":unknown", "inventory"));
    }

    @Override
    public void loadComplete () {

        OreStagesClient.register();
        MinecraftForge.EVENT_BUS.register(new TieredTooltipsClient());
        if (Loader.isModLoaded("jei")) {
            PluginItemStages.registerClientHooks();
        }
    }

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
