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
    public static LockedItems lockedItems = new LockedItems();
    public static PouchConfig pouchOfUnknown = new PouchConfig();
    public static TieredTooltips tieredTooltips = new TieredTooltips();
    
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
        @Config.Comment("Show a question mark for locked items. CTM models keep their original appearance.")
        @Config.RequiresMcRestart
        public boolean hideUnknownItems = false;

        @Config.Comment("Item or model IDs whose models are never hidden (namespace:path, regardless of variant).")
        @Config.RequiresMcRestart
        public String[] excludedItemsModels = {"draconicevolution:energy_storage_core"};
    }

    public static class TieredTooltips {
        @Config.Comment("Only apply tooltip colors once the player has unlocked the item's stage.")
        public boolean respectLockedStages = true;
    }

    public static class LockedItems {
        @Config.Comment("Inventory slots checked for locked items: HANDS_AND_ARMOR or FULL_INVENTORY. A usable pouch is tried before dropping.")
        public String dropScope = "HANDS_AND_ARMOR";
    }
}
