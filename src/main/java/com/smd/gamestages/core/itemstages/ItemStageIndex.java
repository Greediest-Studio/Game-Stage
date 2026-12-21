package com.smd.gamestages.core.itemstages;

import com.smd.gamestages.StageRegistry;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.smd.gamestages.util.NbtUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

public final class ItemStageIndex {

    private static final int WILDCARD = OreDictionary.WILDCARD_VALUE;
    private final Map<Item, Int2ObjectOpenHashMap<Rules>> items = new IdentityHashMap<>();
    private final Map<Item, Int2ObjectOpenHashMap<Rules>> modExclusions = new IdentityHashMap<>();
    private final Map<String, ModRule> mods = new HashMap<>();

    public java.util.Set<String> requiredStages() {
        java.util.Set<String> names = new java.util.LinkedHashSet<>();
        mods.values().forEach(rule -> names.add(rule.stage));
        items.values().forEach(variants -> variants.values().forEach(rule -> {
            if (rule.plain != null) names.add(rule.plain);
            if (rule.tagged != null) names.addAll(rule.tagged.values());
        }));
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

    private static void put (Map<Item, Int2ObjectOpenHashMap<Rules>> items, ItemStack stack, String stage) {

        final Int2ObjectOpenHashMap<Rules> variants = items.computeIfAbsent(stack.getItem(), item -> new Int2ObjectOpenHashMap<>(2));
        final int metadata = stack.getMetadata();
        Rules rules = variants.get(metadata);
        if (rules == null) {
            rules = new Rules();
            variants.put(metadata, rules);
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

    public void remove (ItemStack stack) {

        put(modExclusions, stack, "");
        final Item item = stack.getItem();
        final Int2ObjectOpenHashMap<Rules> variants = items.get(item);
        if (variants == null) {
            return;
        }

        final int metadata = stack.getMetadata();
        final NBTTagCompound tag = ruleTag(stack);
        if (metadata == WILDCARD) {
            variants.values().removeIf(rules -> rules.remove(tag));
        }
        else {
            final Rules rules = variants.get(metadata);
            if (rules != null && rules.remove(tag)) {
                variants.remove(metadata);
            }
        }

        if (variants.isEmpty()) {
            items.remove(item);
        }
    }

    public String get (ItemStack stack) {

        if (stack.isEmpty()) {
            return null;
        }

        final Item item = stack.getItem();
        final String explicit = match(items.get(item), stack);
        if (explicit != null || mods.isEmpty()) {
            return explicit;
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

    private static String match (Int2ObjectOpenHashMap<Rules> variants, ItemStack stack) {

        if (variants == null) {
            return null;
        }

        final int metadata = stack.getMetadata();
        final Rules exact = variants.get(metadata);
        if (exact != null && exact.plain != null) {
            return exact.plain;
        }

        final Rules wildcard = metadata == WILDCARD ? null : variants.get(WILDCARD);
        if (wildcard != null && wildcard.plain != null) {
            return wildcard.plain;
        }

        final NBTTagCompound tag = ruleTag(stack);
        if (tag == null) {
            return null;
        }

        final String stage = exact == null ? null : exact.matchTag(tag);
        return stage != null || wildcard == null ? stage : wildcard.matchTag(tag);
    }

    private static NBTTagCompound ruleTag (ItemStack stack) {

        final NBTTagCompound tag = stack.getTagCompound();
        return tag == null || tag.isEmpty() ? null : tag;
    }

    private static final class ModRule {

        private final String stage;
        private final Map<Item, Int2ObjectOpenHashMap<Rules>> overrides = new IdentityHashMap<>();

        private ModRule (String stage) {
            this.stage = stage;
        }
    }

    private static final class Rules {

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
