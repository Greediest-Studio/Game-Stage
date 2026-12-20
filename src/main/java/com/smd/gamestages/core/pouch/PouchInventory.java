package com.smd.gamestages.core.pouch;

import com.smd.gamestages.config.Configuration;
import com.smd.gamestages.util.NbtUtils;
import com.smd.gamestages.util.StackUtils;
import com.smd.gamestages.util.StackUtils.StackResult;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.ArrayList;
import java.util.List;

final class PouchInventory {

    private PouchInventory() {
    }

    static ItemStack insertItem(ItemStack pouch, ItemStack stack) {
        NBTTagList tagList = getInventoryTag(pouch);
        ItemStack remnant = stack;

        for (int i = 0; i < tagList.tagCount(); i++) {
            NBTBase itemTag = tagList.get(i);
            if (itemTag instanceof NBTTagCompound) {
                ItemStack tagStack = new ItemStack((NBTTagCompound) itemTag);
                StackResult result = StackUtils.stackItem(tagStack, remnant);
                remnant = result.getRemnant();
                tagList.set(i, result.getResult().serializeNBT());
                if (remnant.isEmpty()) {
                    break;
                }
            }
        }
        ItemStack ret;
        if (tagList.tagCount() < Configuration.pouchOfUnknown.pouchCapacity && !remnant.isEmpty()) {
            tagList.appendTag(remnant.serializeNBT());
            ret = ItemStack.EMPTY;
        } else {
            ret = remnant;
        }
        return ret;
    }

    static List<ItemStack> getItems(ItemStack pouch) {
        NBTTagList tagList = getInventoryTag(pouch);
        List<ItemStack> stackList = new ArrayList<>();
        for (NBTBase tag : tagList) {
            if (tag instanceof NBTTagCompound) {
                stackList.add(new ItemStack((NBTTagCompound) tag));
            }
        }
        return stackList;
    }

    static void setItems(ItemStack pouch, List<ItemStack> items) {
        NBTTagCompound tag = NbtUtils.getOrCreateTag(pouch);
        NBTTagList newList = new NBTTagList();
        for (ItemStack stack : items) {
            if(!stack.isEmpty()) {
                newList.appendTag(stack.serializeNBT());
            }
        }
        tag.setTag(ItemPouchOfUnknown.INVENTORY_TAG_NAME, newList);
        pouch.setTagCompound(tag);
    }

    private static NBTTagList getInventoryTag(ItemStack pouch) {
        return (NBTTagList) NbtUtils.getOrCreateSubtag(NbtUtils.getOrCreateTag(pouch),
                ItemPouchOfUnknown.INVENTORY_TAG_NAME, new NBTTagList());
    }
}
