package com.smd.gctstages.core.itemstages;

import com.smd.gctstages.util.NbtUtils;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

public final class ItemNameIndex {
    private final Map<Item, Entry> names = new IdentityHashMap<>();

    public void put(ItemStack stack, String name) {
        Item item = stack.getItem();
        int meta = stack.getMetadata();
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.isEmpty()) tag = null;
        Entry head = names.get(item);
        for (Entry entry = head; entry != null; entry = entry.next) {
            if (entry.meta == meta && Objects.equals(entry.tag, tag)) {
                entry.name = name;
                return;
            }
        }
        names.put(item, new Entry(meta, tag == null ? null : tag.copy(), name, head));
    }

    public String get(ItemStack stack) {
        Entry head = names.get(stack.getItem());
        if (head == null) return null;
        int meta = stack.getMetadata();
        NBTTagCompound query = stack.getTagCompound();
        for (Entry entry = head; entry != null; entry = entry.next) {
            if (matches(entry.meta, entry.tag, meta, query)) return entry.name;
        }
        return null;
    }

    static boolean matches(int meta, NBTTagCompound rule, int queriedMeta, NBTTagCompound query) {
        if (meta != queriedMeta && meta != OreDictionary.WILDCARD_VALUE
                && queriedMeta != OreDictionary.WILDCARD_VALUE) return false;
        if (query == null || query.isEmpty()) return rule == null;
        // Preserve ItemStackMatcher's direction: query keys must occur in the registered tag.
        return rule != null && NbtUtils.arePartiallySimilar(rule, query);
    }

    private static final class Entry {
        final int meta;
        final NBTTagCompound tag;
        final Entry next;
        String name;

        Entry(int meta, NBTTagCompound tag, String name, Entry next) {
            this.meta = meta;
            this.tag = tag;
            this.name = name;
            this.next = next;
        }
    }
}
