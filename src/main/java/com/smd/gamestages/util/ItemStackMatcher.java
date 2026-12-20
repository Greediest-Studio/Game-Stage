package com.smd.gamestages.util;

import com.smd.gamestages.util.ItemStackMap.IStackComparator;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public final class ItemStackMatcher implements IStackComparator {

    public static final IStackComparator INSTANCE = new ItemStackMatcher();

    private ItemStackMatcher() {
    }

    @Override
    public boolean isValid (ItemStack entryStack, Object second) {

        if (second instanceof ItemStack) {

            final ItemStack stack = (ItemStack) second;

            final NBTTagCompound first = NbtUtils.getTagOrEmpty(entryStack);
            final NBTTagCompound two = NbtUtils.getTagOrEmpty(stack);

            return ((!this.isTagEmpty(stack) && NbtUtils.arePartiallySimilar(first, two)) || (this.isTagEmpty(stack) && this.isTagEmpty(entryStack))) && StackUtils.areStacksSimilar(stack, entryStack);
        }

        return false;
    }

    private boolean isTagEmpty (ItemStack stack) {

        return !stack.hasTagCompound() || stack.getTagCompound().getKeySet().isEmpty();
    }
}
