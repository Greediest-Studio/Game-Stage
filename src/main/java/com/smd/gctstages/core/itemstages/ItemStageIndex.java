package com.smd.gctstages.core.itemstages;

import com.smd.gctstages.StageRegistry;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.smd.gctstages.util.NbtUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

public final class ItemStageIndex {

    private static final int WILDCARD = OreDictionary.WILDCARD_VALUE;
    private final Map<Item, Variants> items = new IdentityHashMap<>();
    private final Map<Item, Variants> modExclusions = new IdentityHashMap<>();
    private final Map<String, ModRule> mods = new HashMap<>();

    public java.util.Set<String> requiredStages() {
        java.util.Set<String> names = new java.util.LinkedHashSet<>();
        mods.values().forEach(rule -> names.add(rule.stage));
        items.values().forEach(variants -> variants.forEachRule(rule -> {
            if (rule.plain != null) names.add(rule.plain);
            if (rule.tagged != null) names.addAll(rule.tagged.values());
        }));
        names.remove("");
        return names;
    }

    public void put (ItemStack stack, String stage) {

        put(items, stack, StageRegistry.validate(stage));
    }

    public void putMod (String modId, String stage, Iterable<ItemStack> overrides) {

        stage = StageRegistry.validate(stage);
        final ModRule rule = new ModRule(stage);
        for (final ItemStack override : overrides) {
            if (modId.equals(namespace(override.getItem()))) {
                put(rule.overrides, override, stage);
            }
        }
        ModRule previous = mods.put(modId, rule);
        if (previous != null) StageRegistry.warnConflict(modId, previous.stage, stage);
    }

    public String getModStage(String modId) {
        ModRule rule = mods.get(modId);
        return rule == null ? null : rule.stage;
    }

    private static void put (Map<Item, Variants> items, ItemStack stack, String stage) {

        Item item = stack.getItem();
        int metadata = stack.getMetadata();
        Variants variants = items.get(item);
        Rules rules = variants == null ? null : variants.get(metadata);
        if (rules == null) {
            rules = new Rules(metadata);
            if (variants == null) {
                items.put(item, rules);
            } else {
                Multiple multiple = variants instanceof Multiple
                        ? (Multiple) variants : new Multiple((Rules) variants);
                multiple.entries.put(metadata, rules);
                if (multiple != variants) items.put(item, multiple);
            }
        }

        final NBTTagCompound tag = ruleTag(stack);
        if (tag == null) {
            StageRegistry.warnConflict(stack, rules.plain, stage);
            rules.plain = stage;
        }
        else {
            if (rules.tagged == null) {
                rules.tagged = new LinkedHashMap<>();
            }
            StageRegistry.warnConflict(stack, rules.tagged.put(tag.copy(), stage), stage);
        }
    }

    public void excludeMod(ItemStack stack) {
        put(modExclusions, stack, "");
    }

    public void unstage(ItemStack stack) {
        remove(stack);
        put(items, stack, "");
    }

    public void putAll(Iterable<ItemStack> stacks, String stage) {
        String name = StageRegistry.validate(stage);
        for (ItemStack stack : stacks) put(items, stack, name);
    }

    public void remove (ItemStack stack) {


        final Item item = stack.getItem();
        Variants variants = items.get(item);
        if (variants == null) return;
        int metadata = stack.getMetadata();
        NBTTagCompound tag = ruleTag(stack);
        if (variants instanceof Rules) {
            Rules single = (Rules) variants;
            if ((metadata == WILDCARD || single.metadata == metadata) && single.remove(tag)) {
                items.remove(item);
            }
            return;
        }

        Int2ObjectOpenHashMap<Rules> entries = ((Multiple) variants).entries;
        if (metadata == WILDCARD) {
            entries.values().removeIf(rule -> rule.remove(tag));
        } else {
            Rules rule = entries.get(metadata);
            if (rule != null && rule.remove(tag)) entries.remove(metadata);
        }
        if (entries.isEmpty()) items.remove(item);
        else if (entries.size() == 1) items.put(item, entries.values().iterator().next());
    }

    public String get (ItemStack stack) {

        if (stack.isEmpty()) {
            return null;
        }

        final Item item = stack.getItem();
        final String explicit = match(items.get(item), stack);
        if (explicit != null || mods.isEmpty()) {
            return explicit == null || explicit.isEmpty() ? null : explicit;
        }

        final ModRule mod = mods.get(namespace(item));
        if (mod == null || match(modExclusions.get(item), stack) != null || match(mod.overrides.get(item), stack) != null) {
            return null;
        }
        return mod.stage;
    }

    private static String namespace (Item item) {

        final ResourceLocation name = item.getRegistryName();
        return name == null ? null : name.getNamespace();
    }

    private static String match (Variants variants, ItemStack stack) {

        if (variants == null) {
            return null;
        }

        final int metadata = stack.getMetadata();
        final Rules exact = variants.get(metadata);
        final Rules wildcard = metadata == WILDCARD ? null : variants.get(WILDCARD);
        if ((exact != null && exact.tagged != null) || (wildcard != null && wildcard.tagged != null)) {
            NBTTagCompound tag = ruleTag(stack);
            if (tag != null) {
                String result = exact == null ? null : exact.matchTag(tag);
                if (result == null && wildcard != null) result = wildcard.matchTag(tag);
                if (result != null) return result;
            }
        }
        if (exact != null && exact.plain != null) return exact.plain;
        return wildcard == null ? null : wildcard.plain;
    }

    private static NBTTagCompound ruleTag (ItemStack stack) {

        final NBTTagCompound tag = stack.getTagCompound();
        return tag == null || tag.isEmpty() ? null : tag;
    }

    private static final class ModRule {

        private final String stage;
        private final Map<Item, Variants> overrides = new IdentityHashMap<>();

        private ModRule (String stage) {
            this.stage = stage;
        }
    }

    private interface Variants {
        Rules get(int metadata);
        void forEachRule(java.util.function.Consumer<Rules> consumer);
    }

    private static final class Multiple implements Variants {
        final Int2ObjectOpenHashMap<Rules> entries = new Int2ObjectOpenHashMap<>(2);

        Multiple(Rules first) {
            entries.put(first.metadata, first);
        }

        @Override
        public Rules get(int metadata) {
            return entries.get(metadata);
        }

        @Override
        public void forEachRule(java.util.function.Consumer<Rules> consumer) {
            entries.values().forEach(consumer);
        }
    }

    // The first metadata entry doubles as the per-item index, including any NBT rules.
    private static final class Rules implements Variants {
        private final int metadata;

        Rules(int metadata) {
            this.metadata = metadata;
        }

        @Override
        public Rules get(int metadata) {
            return this.metadata == metadata ? this : null;
        }

        @Override
        public void forEachRule(java.util.function.Consumer<Rules> consumer) {
            consumer.accept(this);
        }


        private String plain;
        private Map<NBTTagCompound, String> tagged;

        private boolean remove (NBTTagCompound tag) {

            if (tag == null) {
                plain = null;
            }
            else if (tagged != null) {
                tagged.remove(tag);
                if (tagged.isEmpty()) {
                    tagged = null;
                }
            }

            return plain == null && tagged == null;
        }

        private String matchTag (NBTTagCompound tag) {

            if (tagged != null) {
                for (final Map.Entry<NBTTagCompound, String> rule : tagged.entrySet()) {
                    if (NbtUtils.arePartiallySimilar(tag, rule.getKey())) {
                        return rule.getValue();
                    }
                }
            }

            return null;
        }
    }
}
