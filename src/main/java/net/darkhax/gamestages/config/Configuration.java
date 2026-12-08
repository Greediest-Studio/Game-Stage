package net.darkhax.gamestages.config;

import net.darkhax.gamestages.addons.pouch.PouchConfig;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@EventBusSubscriber
@Config(modid = "gamestages")
public class Configuration {
    public static Debug debug = new Debug();
    public static RecipeStages recipeStages = new RecipeStages();
    public static HardcoreItemStages hardcoreItemStages = new HardcoreItemStages();
    public static PouchConfig pouchOfUnknown = new PouchConfig();
    
    @SubscribeEvent
    public static void onConfigChangedEvent (ConfigChangedEvent.OnConfigChangedEvent event) {
        
        if (!event.getModID().equalsIgnoreCase("gamestages")) {
            return;
        }
        ConfigManager.sync("gamestages", Config.Type.INSTANCE);
    }
    
    public static class RecipeStages {
        @Config.Comment("Show the required stage on recipe entries in JEI.")
        public boolean showStageName = true;

        @Config.Comment("Show locked recipe entries in JEI.")
        public boolean showRecipe = false;

        @Config.Comment("Log individual output rules and recipe replacements in the CraftTweaker log.")
        public boolean logRecipeDetails = false;
    }

    public static class Debug {
        @Config.Comment("Debug logging for any kind of syncing or changes to a players stage.")
        @Config.Name("Log Debug Data")
        public boolean logDebug = true;
    }

    public static class HardcoreItemStages {
        @Config.Comment("Replace the models of locked items. CTM models are not wrapped.")
        @Config.RequiresMcRestart
        public boolean hideUnknownItems = false;

        @Config.Comment("Item IDs whose models are never hidden.")
        @Config.RequiresMcRestart
        public String[] excludedItemsModels = {"draconicevolution:energy_storage_core"};

        @Config.Comment("Drop locked items from the entire inventory on the server. This can prevent the pouch from collecting those items later.")
        public boolean dropUnknownItems = false;
    }
}
