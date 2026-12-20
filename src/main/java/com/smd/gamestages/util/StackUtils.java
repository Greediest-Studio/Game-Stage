package com.smd.gamestages.util;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.oredict.OreDictionary;

public final class StackUtils {

    private StackUtils() {
    }

    public static boolean areStacksSimilar (@Nonnull ItemStack firstStack, @Nonnull ItemStack secondStack) {

        return firstStack.getItem() == secondStack.getItem() && areStacksSameMeta(firstStack, secondStack);
    }

    public static boolean areStacksSameMeta (@Nonnull ItemStack first, @Nonnull ItemStack second) {

        return first.getMetadata() == second.getMetadata() || first.getMetadata() == OreDictionary.WILDCARD_VALUE || second.getMetadata() == OreDictionary.WILDCARD_VALUE;
    }

    public static String getStackIdentifier (ItemStack stack) {

        return stack != null && !stack.isEmpty() ? stack.getItem().getRegistryName().toString() : "minecraft:air";
    }

    public static StackResult stackItem(ItemStack existing, ItemStack another) {
        int limit = another.getMaxStackSize();
        if (!existing.isEmpty()) {
            if (!ItemHandlerHelper.canItemStacksStack(another, existing)) {
                return new StackResult(existing, another);
            }
            limit -= existing.getCount();
        }
        if (limit <= 0) {
            return new StackResult(existing, another);
        }
        boolean reachedLimit = another.getCount() > limit;
        if (existing.isEmpty()) {
            existing = reachedLimit ? ItemHandlerHelper.copyStackWithSize(another, limit) : another;
        } else {
            existing.grow(reachedLimit ? limit : another.getCount());
        }
        ItemStack result = existing;
        ItemStack remnant = reachedLimit ? ItemHandlerHelper.copyStackWithSize(another, another.getCount() - limit) : ItemStack.EMPTY;
        return new StackResult(result, remnant);
    }

    public static class StackResult {
        private final ItemStack result;
        private final ItemStack remnant;

        public StackResult(ItemStack result, ItemStack remnant) {
            this.result = result;
            this.remnant = remnant;
        }

        public ItemStack getResult() {
            return result;
        }

        public ItemStack getRemnant() {
            return remnant;
        }
    }
}
