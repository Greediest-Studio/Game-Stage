package net.darkhax.gamestages.config;

import java.util.HashMap;
import java.util.Map;

import net.darkhax.gamestages.Tags;
import net.darkhax.gamestages.addons.pouch.PouchConfig;
import net.darkhax.gamestages.data.GameStageSaveHandler;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigCategory;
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
    public static ItemStages itemStages = new ItemStages();

    @Config.Comment("One stage list per fake player, keyed by its exact name. Use /gamestage reloadfakes after editing the file.")
    public static Map<String, String[]> fakePlayers = new HashMap<>();
    
    @SubscribeEvent
    public static void onConfigChangedEvent (ConfigChangedEvent.OnConfigChangedEvent event) {
        
        if (!event.getModID().equalsIgnoreCase("gamestages")) {
            return;
        }
        ConfigManager.sync("gamestages", Config.Type.INSTANCE);
        GameStageSaveHandler.applyFakePlayerConfig();
    }
    
    public static void readFakePlayersFromDisk () {
        final net.minecraftforge.common.config.Configuration main = ConfigManager.getConfiguration(Tags.MOD_ID, "");
        final ConfigCategory cached = main.getCategory("general.fakeplayers");
        // The File constructor replaces malformed configs. An explicit load leaves the user's file untouched.
        final net.minecraftforge.common.config.Configuration disk = new net.minecraftforge.common.config.Configuration();
        disk.file = main.getConfigFile();
        if (!disk.file.isFile() || !disk.file.canRead()) {
            throw new IllegalStateException("Cannot read " + disk.file);
        }
        disk.load();
        final ConfigCategory saved = disk.getCategory(cached.getQualifiedName());

        // Keep Forge's next config GUI save from restoring players removed on disk.
        cached.clear();
        cached.putAll(saved);
        fakePlayers.clear();
        cached.forEach((name, property) -> fakePlayers.put(name, property.getStringList()));
    }

    public static class ItemStages {
        @Config.Comment("Allow players to hold restricted items.")
        public boolean allowHoldingRestricted = false;
        @Config.Comment("Allow players to hold items with a restricted enchantment.")
        public boolean allowHoldingRestrictedEnchant = true;
        @Config.Comment("Allow players to equip restricted items.")
        public boolean allowEquipRestricted = false;
        @Config.Comment("Allow players to interact with restricted items.")
        public boolean allowInteractRestricted = false;
        @Config.Comment("Hide restricted items in JEI.")
        public boolean hideRestrictionsInJEI = true;
        @Config.Comment("Change tooltips for restricted items.")
        public boolean changeRestrictionTooltip = true;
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
