package com.smd.gctstages.integration.crafttweaker;

import com.smd.gctstages.StageRegistry;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.GameStages")
public final class GameStagesCrT {
    private static final Map<String, Map<Object, String>> custom = new HashMap<>();

    static {
        StageRegistry.track(() -> custom.values().stream().flatMap(map -> map.values().stream())
                .collect(java.util.stream.Collectors.toSet()));
    }

    private GameStagesCrT() {}

    @ZenMethod
    public static void declare(String stage) {
        StageRegistry.register(stage);
    }

    @ZenMethod
    public static String[] getStages() {
        return StageRegistry.getStages().toArray(new String[0]);
    }

    @ZenMethod
    public static boolean isDeclared(String stage) {
        return StageRegistry.getStages().contains(StageRegistry.validate(stage));
    }

    private static void put(String type, Object key, String stage) {
        if (type == null || type.trim().isEmpty()) throw new IllegalArgumentException("Missing custom stage type");
        Objects.requireNonNull(key, "Missing custom stage key");
        String name = StageRegistry.validate(stage);
        String previous = custom.computeIfAbsent(type, ignored -> new LinkedHashMap<>()).put(key, name);
        StageRegistry.warnConflict(type + "/" + key, previous, name);
    }

    @ZenMethod
    public static void addCustom(String type, IIngredient ingredient, String stage) {
        put(type, ingredient, stage);
    }

    @ZenMethod
    public static String getCustomStage(String type, IItemStack item) {
        Map<Object, String> rules = custom.get(type);
        if (rules == null) return null;
        for (Map.Entry<Object, String> entry : rules.entrySet()) {
            if (entry.getKey() instanceof IIngredient && ((IIngredient) entry.getKey()).matches(item)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static String lookup(String type, Object key) {
        Map<Object, String> rules = custom.get(type);
        return rules == null ? null : rules.get(key);
    }

    @ZenMethod
    public static void addCustom(String type, String key, String stage) {
        put(type, key, stage);
    }

    @ZenMethod
    public static String getCustomStage(String type, String key) {
        return lookup(type, key);
    }

    @ZenMethod
    public static void addCustom(String type, int key, String stage) {
        put(type, key, stage);
    }

    @ZenMethod
    public static String getCustomStage(String type, int key) {
        return lookup(type, key);
    }

    @ZenMethod
    public static String define(String stage) {
        return StageRegistry.register(stage);
    }

    @ZenMethod
    public static void declareAll(String[] stages) {
        for (String stage : stages) declare(stage);
    }
}
