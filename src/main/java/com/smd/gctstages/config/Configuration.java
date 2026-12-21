package com.smd.gctstages.config;

import java.util.HashMap;
import java.util.Map;

import com.smd.gctstages.Stages;
import com.smd.gctstages.Tags;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = Tags.MOD_ID)
public class Configuration {
    public static FlightConfig flightStages = new FlightConfig();

    public enum FlightMode { ALWAYS_ALLOW, ALWAYS_DENY, DENY_LIST, ALLOW_LIST }

    public static class FlightConfig {
        public boolean enabled = true;
        public boolean restrictCreativeFlight = true;
        public boolean restrictElytra = true;
        public boolean ignoreCreativePlayers = true;
        @Config.Comment("Comma-separated stages required in every dimension. Empty means no global requirement.")
        public String needGameStages = "";
        @Config.Name("List")
        @Config.Comment("Additional required stages, one per line. Example nether_flight:[-1,7]. All matching stages are required.")
        public String[] list = {};
        @Config.Comment("ALWAYS_ALLOW still checks stages. DENY_LIST bans listed dimensions. ALLOW_LIST bans unlisted dimensions.")
        public FlightMode mode = FlightMode.ALWAYS_ALLOW;
        public int[] dimensionIdList = {};
        public boolean sendStatusMessage = true;
        @Config.RangeInt(min = 0)
        @Config.Comment("Seconds between messages per player.")
        public int messageCooldown = 3;
        public String fixedStatusMessage = "";
    }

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
        @Config.RangeInt(min = 1)
        @Config.Comment("Ticks between server inventory scans. Use 1 to scan every tick. Pickup events are handled immediately.")
        public int scanIntervalTicks = 5;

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
                com.smd.gctstages.core.FlightStages.reload();
            }
        }
    }
}
