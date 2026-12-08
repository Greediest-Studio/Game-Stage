package net.darkhax.gamestages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.darkhax.gamestages.addons.dimstages.DimensionStages;
import net.darkhax.gamestages.addons.itemstages.ItemStages;
import net.darkhax.gamestages.addons.mobstages.MobStages;
import net.darkhax.gamestages.addons.orestages.OreTiersEventHandler;
import net.darkhax.gamestages.addons.orestages.compat.theoneprobe.TOPCompatibility;
import net.darkhax.gamestages.addons.recipestages.RecipeStages;
import net.darkhax.gamestages.addons.tconstruct.TinkerStages;
import net.darkhax.gamestages.addons.zenstages.common.command.Commands;
import net.darkhax.gamestages.commands.CommandStageTree;
import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.darkhax.gamestages.packet.PacketSyncClient;
import net.darkhax.gamestages.proxy.GameStagesServer;
import net.darkhax.gamestages.world.storage.loot.conditions.LootConditionStaged;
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
    private final ItemStages itemStages = new ItemStages();

    @SidedProxy(clientSide = "net.darkhax.gamestages.proxy.GameStagesClient",
                serverSide = "net.darkhax.gamestages.proxy.GameStagesServer")
    public static GameStagesServer proxy;
    
    @EventHandler
    public void preInit (FMLPreInitializationEvent event) {
        
        // Packets
        NETWORK.registerMessage(PacketSyncClient.Handler.class, PacketSyncClient.class, 0, Side.CLIENT);
        
        GameStageSaveHandler.reloadFakePlayers();
        
        LootConditionManager.registerCondition(new LootConditionStaged.Serializer());
        DimensionStages.register();
        MobStages.register();
        itemStages.preInit(event);
        MinecraftForge.EVENT_BUS.register(new OreTiersEventHandler());
        proxy.preInit();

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
            event.registerServerCommand(new Commands());
        }
    }
}
