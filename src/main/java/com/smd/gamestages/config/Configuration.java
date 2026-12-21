package com.smd.gamestages.config;

import java.util.HashMap;
import java.util.Map;

import com.smd.gamestages.Stages;
import com.smd.gamestages.Tags;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = Tags.MOD_ID)
public class Configuration {

    @Config.Name("Debug")
    public static Debug debug = new Debug();

    @Config.Name("Recipe Stages")
    public static RecipeStages recipeStages = new RecipeStages();

    @Config.Name("Item Stages")
    public static ItemStages itemStages = new ItemStages();

    @Config.Name("Hardcore Item Stages")
    public static HardcoreItemStages hardcoreItemStages = new HardcoreItemStages();

    @Config.Name("Locked Items")
    public static LockedItems lockedItems = new LockedItems();

    @Config.Name("Pouch of Unknown")
    public static PouchOfUnknown pouchOfUnknown = new PouchOfUnknown();

    @Config.Name("Tiered Tooltips")
    public static TieredTooltips tieredTooltips = new TieredTooltips();

    @Config.Comment("One stage list per fake player, keyed by exact name. Restart the game or server after editing the file.")
    public static Map<String, String[]> fakePlayers = new HashMap<>();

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
        @Config.Comment("Inventory slots checked for locked items. A usable pouch is tried before dropping.")
        public DropScope dropScope = DropScope.FULL_INVENTORY;
    }

    public enum DropScope {
        HANDS_AND_ARMOR,
        FULL_INVENTORY
    }

    public static class PouchOfUnknown {
        @Config.Comment("Register the Pouch of Unknown and enable inventory handling. Use the same value on client and server.")
        @Config.RequiresMcRestart
        public boolean enabled = true;

        @Config.LangKey("pouchofunknown.config.show_message")
        @Config.Comment("Show a message when a locked item is dropped or stored in a pouch.")
        public boolean showMessage = true;

        @Config.RangeInt(min = 1, max = 4096)
        @Config.LangKey("pouchofunknown.config.pouch_capacity")
        @Config.Comment("Maximum number of item stacks a pouch can hold.")
        public int pouchCapacity = 540;

        @Config.LangKey("pouchofunknown.config.show_item_name")
        @Config.Comment("Show the item's actual display name in messages instead of its unfamiliar name.")
        public boolean showItemName = false;

        @Config.LangKey("pouchofunknown.config.destroy_item_without_pouch")
        @Config.Comment("When pouches are enabled, destroy locked items removed from inventory that no usable pouch can store.")
        public boolean destroyItemWithoutPouch = false;

        @Config.LangKey("pouchofunknown.config.pickup_event")
        @Config.Comment("Try to store locked ground pickups directly in a usable pouch. Otherwise normal pickup and inventory checks apply.")
        public boolean enablePickupDetection = true;

        @Config.LangKey("pouchofunknown.config.disabled_stages")
        @Config.Comment("Destroy items restricted by any of these stages instead of storing them in a pouch.")
        public String[] disabledStagesList = {"disabled"};
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID)
    private static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (Tags.MOD_ID.equals(event.getModID())) {
                ConfigManager.sync(Tags.MOD_ID, Config.Type.INSTANCE);
                Stages.applyFakePlayerConfig();
            }
        }
    }
}
