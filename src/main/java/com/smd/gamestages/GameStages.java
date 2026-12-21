package com.smd.gamestages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.smd.gamestages.commands.CommandBatchStages;
import com.smd.gamestages.commands.CommandStageTree;
import com.smd.gamestages.core.dimstages.DimensionStages;
import com.smd.gamestages.core.itemstages.ItemStages;
import com.smd.gamestages.core.lootstages.LootConditionStaged;
import com.smd.gamestages.core.mobstages.MobStages;
import com.smd.gamestages.core.orestages.OreTiersEventHandler;
import com.smd.gamestages.data.StageCapability;
import com.smd.gamestages.integration.baubles.PouchBaublesCompat;
import com.smd.gamestages.integration.crafttweaker.recipestages.RecipeStages;
import com.smd.gamestages.integration.crafttweaker.stages.ZenStager;
import com.smd.gamestages.integration.tconstruct.TinkerStages;
import com.smd.gamestages.integration.theoneprobe.TOPCompatibility;
import com.smd.gamestages.network.PacketSyncStages;
import com.smd.gamestages.proxy.CommonProxy;
import net.minecraft.world.storage.loot.conditions.LootConditionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(   modid = Tags.MOD_ID,
        name = Tags.MOD_NAME,
        version = Tags.VERSION,
        dependencies = "required-client:mixinbooter@[11.0,)")
public class GameStages {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);
    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
    public static final CommandStageTree COMMAND = new CommandStageTree();

    @SidedProxy(clientSide = "com.smd.gamestages.proxy.ClientProxy",
                serverSide = "com.smd.gamestages.proxy.CommonProxy")
    public static CommonProxy proxy;
    
    @EventHandler
    public void preInit (FMLPreInitializationEvent event) {
        
        // Packets
        NETWORK.registerMessage(PacketSyncStages.Handler.class, PacketSyncStages.class, 0, Side.CLIENT);
        
        StageCapability.register();
        Stages.applyFakePlayerConfig();
        
        LootConditionManager.registerCondition(new LootConditionStaged.Serializer());
        DimensionStages.register();
        MobStages.register();
        MinecraftForge.EVENT_BUS.register(new ItemStages());
        MinecraftForge.EVENT_BUS.register(new OreTiersEventHandler());
        proxy.preInit();

        if (Loader.isModLoaded("baubles")) {
            PouchBaublesCompat.register();
        }

        if (Loader.isModLoaded("theoneprobe")) {
            TOPCompatibility.load();
        }

        if (Loader.isModLoaded("crafttweaker")) {
            RecipeStages.register();
        }

        if (Loader.isModLoaded("tconstruct")) {
            TinkerStages.register();
        }
    }

    @EventHandler
    public void loadComplete (FMLLoadCompleteEvent event) {

        MobStages.validateRules();
        proxy.loadComplete();
    }

    @EventHandler
    public void serverStarting (FMLServerStartingEvent event) {

        event.registerServerCommand(COMMAND);
        if (Loader.isModLoaded("crafttweaker")) {
            event.registerServerCommand(new CommandBatchStages(ZenStager::getDeclaredStageNames));
        }
    }
}
