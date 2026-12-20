package com.smd.gamestages.util;

import javax.annotation.Nonnull;

import com.smd.gamestages.Tags;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class StackUtils {

    private static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);

    private StackUtils() {
    }

    public static boolean areStacksSimilar (@Nonnull ItemStack firstStack, @Nonnull ItemStack secondStack) {

        return firstStack.getItem() == secondStack.getItem() && areStacksSameMeta(firstStack, secondStack);
    }

    public static boolean areStacksSameMeta (@Nonnull ItemStack first, @Nonnull ItemStack second) {

        return first.getMetadata() == second.getMetadata() || first.getMetadata() == OreDictionary.WILDCARD_VALUE || second.getMetadata() == OreDictionary.WILDCARD_VALUE;
    }

    public static NonNullList<ItemStack> findVariations (Item item) {

        final NonNullList<ItemStack> items = NonNullList.create();

        for (final CreativeTabs tab : item.getCreativeTabs()) {

            if (tab == null) {

                // Enchanted books are a special case in vanilla
                if (item == Items.ENCHANTED_BOOK) {

                    item.getSubItems(CreativeTabs.SEARCH, items);
                }

                items.add(new ItemStack(item));
            }

            else {

                // Create a second list to prevent the item from modifying the harvested list.
                final NonNullList<ItemStack> subItems = NonNullList.create();

                try {

                    item.getSubItems(tab, subItems);
                }

                catch (final Exception e) {

                    LOGGER.error("Caught the following exception while getting sub items for {}. It should be reported to that mod's author.", item.getRegistryName());
                    LOGGER.catching(e);
                }

                items.addAll(subItems);
            }
        }

        return items;
    }

    public static ItemStack[] getAllItems (Item item) {

        return findVariations(item).toArray(new ItemStack[0]);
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
