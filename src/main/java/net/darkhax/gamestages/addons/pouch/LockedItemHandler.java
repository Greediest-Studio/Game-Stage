package net.darkhax.gamestages.addons.pouch;

import net.darkhax.gamestages.GameStageHelper;
import net.darkhax.gamestages.Tags;
import net.darkhax.gamestages.addons.itemstages.ConfigurationHandler;
import net.darkhax.gamestages.addons.itemstages.ItemStages;
import net.darkhax.gamestages.config.Configuration;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = Tags.MOD_ID)
public final class LockedItemHandler {

    private LockedItemHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END || event.player.isCreative() || event.player.isSpectator() || !event.player.isEntityAlive()) {
            return;
        }

        EntityPlayer player = event.player;
        InventoryPlayer inventory = player.inventory;
        boolean fullInventory = "FULL_INVENTORY".equals(Configuration.lockedItems.dropScope);
        int armorStart = inventory.mainInventory.size();
        int offhandStart = armorStart + inventory.armorInventory.size();
        ItemStack pouch = null;
        for (int slot = fullInventory ? 0 : inventory.currentItem; slot < inventory.getSizeInventory();
                slot = !fullInventory && slot == inventory.currentItem ? armorStart : slot + 1) {
            boolean hand = slot == inventory.currentItem || slot >= offhandStart;
            boolean armor = slot >= armorStart && slot < offhandStart;
            boolean equipmentRestricted = hand && !ConfigurationHandler.allowHoldingRestricted || armor && !ConfigurationHandler.allowEquipRestricted;
            if (!fullInventory && !equipmentRestricted) {
                continue;
            }

            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            boolean checkEnchant = equipmentRestricted && (!hand || !ConfigurationHandler.allowHoldingRestrictedEnchant);
            String stage = getLockedStage(player, stack, checkEnchant);
            if (stage == null) {
                continue;
            }
            if (pouch == null) {
                pouch = findUsablePouch(player);
            }

            inventory.setInventorySlotContents(slot, ItemStack.EMPTY);
            boolean triedPouch = !pouch.isEmpty() && stack != pouch;
            ItemStack remainder = triedPouch ? storeInPouch(player, pouch, stack, stage) : stack;
            if (remainder.isEmpty()) {
                continue;
            }

            boolean destroy = ItemPouchOfUnknown.isRegistered() && Configuration.pouchOfUnknown.destroyItemWithoutPouch;
            if (!destroy) {
                player.dropItem(remainder, false);
            }
            if (triedPouch) {
                notifyPouch(player, destroy ? "pouchofunknown.full_destroy_message" : "pouchofunknown.full_message",
                        TextFormatting.YELLOW, getDisplayName(remainder), "\n");
            } else if (destroy) {
                notifyPouch(player, "pouchofunknown.destroy_message", TextFormatting.YELLOW, getDisplayName(remainder), "\n");
            } else {
                ItemStages.sendDropMessage(player, remainder);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityItemPickup(EntityItemPickupEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.world.isRemote || player.isCreative() || player.isSpectator() || !ItemPouchOfUnknown.isRegistered()
                || !Configuration.pouchOfUnknown.enablePickupDetection) {
            return;
        }

        ItemStack stack = event.getItem().getItem();
        String stage = getLockedStage(player, stack, false);
        if (stage == null) {
            return;
        }
        ItemStack pouch = findUsablePouch(player);
        if (pouch.isEmpty()) {
            return;
        }

        event.setCanceled(true);
        ItemStack remainder = storeInPouch(player, pouch, stack, stage);
        if (remainder.isEmpty()) {
            event.getItem().setDead();
        } else {
            event.getItem().setItem(remainder);
            if (Configuration.pouchOfUnknown.showMessage) {
                player.sendStatusMessage(new TextComponentTranslation("pouchofunknown.cant_pickup_pouch_full_message")
                        .setStyle(new Style().setColor(TextFormatting.YELLOW)), true);
            }
        }
    }

    private static ItemStack storeInPouch(EntityPlayer player, ItemStack pouch, ItemStack stack, String stage) {
        for (String disabledStage : Configuration.pouchOfUnknown.disabledStagesList) {
            if (stage.equals(disabledStage)) {
                notifyPouch(player, "pouchofunknown.disabled_item_message", TextFormatting.RED);
                return ItemStack.EMPTY;
            }
        }

        ItemStack remainder = Util.insertItem(pouch, stack);
        if (remainder.isEmpty()) {
            notifyPouch(player, "pouchofunknown.pickup_message", TextFormatting.YELLOW, getDisplayName(stack));
        }
        return remainder;
    }

    private static ItemStack findUsablePouch(EntityPlayer player) {
        if (!ItemPouchOfUnknown.isRegistered()) {
            return ItemStack.EMPTY;
        }
        if (Loader.isModLoaded("baubles")) {
            ItemStack equipped = PouchBaublesCompat.findEquippedPouch(player);
            if (!equipped.isEmpty()) {
                return equipped;
            }
        }
        for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (ItemPouchOfUnknown.isPouch(stack) && isUnlocked(player, stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    static boolean isUnlocked(EntityPlayer player, ItemStack stack) {
        return getLockedStage(player, stack, true) == null;
    }

    private static String getLockedStage(EntityPlayer player, ItemStack stack, boolean checkEnchant) {
        String stage = ItemStages.getStage(stack);
        if (stage != null && !GameStageHelper.hasStage(player, stage)) {
            return stage;
        }
        if (checkEnchant) {
            String enchantStage = ItemStages.getEnchantStage(stack);
            if (enchantStage != null && !GameStageHelper.hasStage(player, enchantStage)) {
                return enchantStage;
            }
        }
        return null;
    }

    private static void notifyPouch(EntityPlayer player, String key, TextFormatting color, Object... arguments) {
        if (Configuration.pouchOfUnknown.showMessage) {
            player.sendMessage(new TextComponentTranslation(key, arguments).setStyle(new Style().setColor(color)));
        }
    }

    private static String getDisplayName(ItemStack stack) {
        String name = Configuration.pouchOfUnknown.showItemName ? stack.getDisplayName() : ItemStages.CUSTOM_NAMES.get(stack);
        if (name == null) {
            name = new TextComponentTranslation("pouchofunknown.unfamiliar.default.name").getFormattedText();
        }
        return TextFormatting.GOLD + name + TextFormatting.YELLOW + " * " + TextFormatting.AQUA + stack.getCount() + TextFormatting.YELLOW;
    }
}
