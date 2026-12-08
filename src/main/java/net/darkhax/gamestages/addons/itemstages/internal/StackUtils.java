package net.darkhax.gamestages.addons.itemstages.internal;

import javax.annotation.Nonnull;

import net.darkhax.gamestages.GameStages;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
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

                    GameStages.LOGGER.error("Caught the following exception while getting sub items for {}. It should be reported to that mod's author.", item.getRegistryName().toString());
                    GameStages.LOGGER.catching(e);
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

    public static NBTTagCompound getTagCleanly (ItemStack stack) {

        return stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
    }

}
