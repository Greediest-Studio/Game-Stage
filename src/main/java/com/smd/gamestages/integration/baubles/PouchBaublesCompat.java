package com.smd.gamestages.integration.baubles;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.IBauble;
import baubles.api.cap.IBaublesItemHandler;
import com.smd.gamestages.core.pouch.ItemPouchOfUnknown;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class PouchBaublesCompat {

    private PouchBaublesCompat() {
    }

    public static void register() {
        ItemPouchOfUnknown.registerEquipmentIntegration(WearablePouch::new, PouchBaublesCompat::findEquippedPouch);
    }

    private static ItemStack findEquippedPouch(EntityPlayer player) {
        IBaublesItemHandler baubles = BaublesApi.getBaublesHandler(player);
        if (baubles != null) {
            for (int slot = 0; slot < baubles.getSlots(); slot++) {
                ItemStack stack = baubles.getStackInSlot(slot);
                if (ItemPouchOfUnknown.isUsableBy(player, stack)) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static final class WearablePouch extends ItemPouchOfUnknown implements IBauble {

        @Override
        public BaubleType getBaubleType(ItemStack stack) {
            return BaubleType.TRINKET;
        }
    }
}
