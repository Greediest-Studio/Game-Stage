package net.darkhax.gamestages;

import net.darkhax.bookshelf.BookshelfRegistry;
import net.darkhax.bookshelf.command.CommandTree;
import net.darkhax.bookshelf.lib.LoggingHelper;
import net.darkhax.bookshelf.network.NetworkHandler;
import net.darkhax.gamestages.commands.CommandStageTree;
import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.darkhax.gamestages.packet.PacketSyncClient;
import net.darkhax.gamestages.proxy.GameStagesServer;
import net.darkhax.gamestages.world.storage.loot.conditions.LootConditionStaged;
import net.minecraft.world.storage.loot.conditions.LootConditionManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, dependencies = "required-after:bookshelf@[2.2.458,);")
public class GameStages {

    public static final LoggingHelper LOG = new LoggingHelper("gamestages");
    public static final NetworkHandler NETWORK = new NetworkHandler("gamestages");
    public static final CommandTree COMMAND = new CommandStageTree();
    
    /**
     * If you're not me (Darkhax), don't make any calls to the proxy!!!
     */
    @SidedProxy(clientSide = "net.darkhax.gamestages.proxy.GameStagesClient",
                serverSide = "net.darkhax.gamestages.proxy.GameStagesServer")
    public static GameStagesServer proxy;
    
    @EventHandler
    public void preInit (FMLPreInitializationEvent event) {
        
        // Packets
        NETWORK.register(PacketSyncClient.class, Side.CLIENT);
        
        BookshelfRegistry.addCommand(COMMAND);
        GameStageSaveHandler.reloadFakePlayers();
        
        LootConditionManager.registerCondition(new LootConditionStaged.Serializer());
    }
}