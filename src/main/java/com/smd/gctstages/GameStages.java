package com.smd.gctstages;

import com.smd.gctstages.core.FlightStages;
import com.smd.gctstages.integration.crafttweaker.StageEventExpansion;
import com.smd.gctstages.integration.ftbquests.FTBQuestsCompat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.smd.gctstages.commands.CommandStageTree;
import com.smd.gctstages.core.itemstages.ItemStages;
import com.smd.gctstages.core.LootStages;
import com.smd.gctstages.core.mobstages.MobStages;
import com.smd.gctstages.core.miningstages.MiningStagesEventHandler;
import com.smd.gctstages.core.orestages.OreTiersEventHandler;
import com.smd.gctstages.data.StageCapability;
import com.smd.gctstages.integration.baubles.PouchBaublesCompat;
import com.smd.gctstages.integration.tconstruct.TinkerStages;
import com.smd.gctstages.integration.theoneprobe.TOPCompatibility;
import com.smd.gctstages.network.PacketSyncStages;
import com.smd.gctstages.proxy.CommonProxy;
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

    @SidedProxy(clientSide = "com.smd.gctstages.proxy.ClientProxy",
                serverSide = "com.smd.gctstages.proxy.CommonProxy")
    public static CommonProxy proxy;
    
    @EventHandler
    public void preInit (FMLPreInitializationEvent event) {
        
        // Packets
        NETWORK.registerMessage(PacketSyncStages.Handler.class, PacketSyncStages.class, 0, Side.CLIENT);
        
        StageCapability.register();
        if (Loader.isModLoaded("ftbquests") && !Loader.isModLoaded("gamestages")) {
            FTBQuestsCompat.register();
            Stages.questRefresh = FTBQuestsCompat::refresh;
        }
        if (Loader.isModLoaded("crafttweaker")) {
            MinecraftForge.EVENT_BUS.register(StageEventExpansion.class);
        }
        Stages.applyFakePlayerConfig();
        FlightStages.reload();
        
        LootConditionManager.registerCondition(new LootStages.Serializer());
        MobStages.register();
        MinecraftForge.EVENT_BUS.register(new ItemStages());
        MinecraftForge.EVENT_BUS.register(new MiningStagesEventHandler());
        MinecraftForge.EVENT_BUS.register(new OreTiersEventHandler());
        proxy.preInit();

        if (Loader.isModLoaded("baubles")) {
            PouchBaublesCompat.register();
        }

        if (Loader.isModLoaded("theoneprobe")) {
            TOPCompatibility.load();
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
    }
}
