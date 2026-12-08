package net.darkhax.gamestages.addons.pouch;

import net.minecraftforge.common.config.Config;

public class PouchConfig {
    @Config.Comment("Register the Pouch of Unknown and enable its inventory handling. Keep this setting the same on the client and server.")
    @Config.RequiresMcRestart
    public boolean enabled = true;

    @Config.LangKey("pouchofunknown.config.show_message")
    @Config.Comment("Whether to show a message when a player drops an unknown item or puts it into the pouch. [default: true]")
    public boolean showMessage = true;

    @Config.RangeInt(min = 1, max = 4096)
    @Config.LangKey("pouchofunknown.config.pouch_capacity")
    @Config.Comment("The maximum stacks of items that a pouch can hold. [default: 540]")
    public int pouchCapacity = 540;

    @Config.LangKey("pouchofunknown.config.show_item_name")
    @Config.Comment({
            "Whether to show item's actual display name when it's thown away or put into pouch.",
            "If set to false, the item's unfamiliar name will be shown instead. [default: false]"})
    public boolean showItemName = false;

    @Config.LangKey("pouchofunknown.config.destroy_item_without_pouch")
    @Config.Comment({
            "When pouches are enabled, destroy locked items removed from inventory if there is no usable pouch or if it cannot hold the remainder. [default: false]"})
    public boolean destroyItemWithoutPouch = false;

    @Config.LangKey("pouchofunknown.config.pickup_event")
    @Config.Comment({
            "Try to put locked ground pickups directly into a usable pouch. Without a usable pouch, normal pickup and the configured inventory scan apply. [default: true]"})
    public boolean enablePickupDetection = true;

    @Config.LangKey("pouchofunknown.config.disabled_stages")
    @Config.Comment({
            "If an item is staged to any of these stages, it will be destroyed instead of being put into the pouch. [default: [disabled]]"})
    public String[] disabledStagesList = {"disabled"};

}
