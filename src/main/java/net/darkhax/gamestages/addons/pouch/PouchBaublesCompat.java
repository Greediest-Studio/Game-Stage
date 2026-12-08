package net.darkhax.gamestages.addons.pouch;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.IBauble;
import baubles.api.cap.IBaublesItemHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

final class PouchBaublesCompat {

    private PouchBaublesCompat() {
    }

    static ItemPouchOfUnknown createPouch() {
        return new WearablePouch();
    }

    static ItemStack findEquippedPouch(EntityPlayer player) {
        IBaublesItemHandler baubles = BaublesApi.getBaublesHandler(player);
        if (baubles != null) {
            for (int slot = 0; slot < baubles.getSlots(); slot++) {
                ItemStack stack = baubles.getStackInSlot(slot);
                if (ItemPouchOfUnknown.isPouch(stack) && LockedItemHandler.isUnlocked(player, stack)) {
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
