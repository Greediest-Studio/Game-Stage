package net.darkhax.gamestages.addons.itemstages.internal;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.item.ItemStack;

/**
 * This implementation of HashMap allows for an ItemStack to be used as a key. This version of
 * the map uses IStackComparator which allows for custom equivalence checks to be made. This
 * allows for item stacks which are similar, but not actually the same object to be considered
 * equal.
 */
public class ItemStackMap<T> extends HashMap<ItemStack, T> {

    /**
     * The stack comparator instance.
     */
    private final IStackComparator comparator;

    /**
     * Constructor for an item stack map. This map allows itemstacks to be used as a key.
     *
     * @param comparator This is required to determine how map similarities are determined.
     */
    public ItemStackMap(IStackComparator comparator) {

        this.comparator = comparator;
    }

    @Override
    public boolean containsKey (Object key) {

        for (final Map.Entry<ItemStack, T> entry : this.entrySet()) {

            if (this.comparator.isValid(entry.getKey(), key)) {

                return true;
            }
        }

        return super.containsKey(key);
    }

    @Override
    public T remove (Object key) {

        final Iterator<Map.Entry<ItemStack, T>> iterator = this.entrySet().iterator();

        while (iterator.hasNext()) {

            final Map.Entry<ItemStack, T> entry = iterator.next();

            if (this.comparator.isValid(entry.getKey(), key)) {

                iterator.remove();
            }
        }

        return super.remove(key);
    }

    @Override
    public T get (Object key) {

        for (final Map.Entry<ItemStack, T> entry : this.entrySet()) {

            if (this.comparator.isValid(entry.getKey(), key)) {

                return entry.getValue();
            }
        }

        return super.get(key);
    }

    /**
     * Functional interface for comparing item stacks for the purpose of map sorting.
     */
    public interface IStackComparator {

        /**
         * Checks if something is valid for the map.
         *
         * @param first The first itemstack to compare.
         * @param second The second object to compare.
         * @return Whether or not the objects are equal enough to be considered the same.
         */
        boolean isValid (ItemStack first, Object second);
    }
}
