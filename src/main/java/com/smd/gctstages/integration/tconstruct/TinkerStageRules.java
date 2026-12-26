package com.smd.gctstages.integration.tconstruct;

import com.smd.gctstages.StageRegistry;
import java.util.HashSet;
import java.util.Set;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

public final class TinkerStageRules {

    static final Set<String> GENERAL_CRAFTING_STAGES = new HashSet<>();
    static final Set<String> GENERAL_PART_REPLACING_STAGES = new HashSet<>();
    static final Set<String> GENERAL_PART_BUILDING_STAGES = new HashSet<>();
    static final Set<String> GENERAL_MODIFIER_STAGES = new HashSet<>();
    static final Multimap<String, String> TOOL_CRAFTING_STAGES = HashMultimap.create();
    static final Multimap<String, String> TOOL_MATERIAL_STAGES = HashMultimap.create();
    static final Multimap<String, String> TOOL_MODIFIER_STAGES = HashMultimap.create();

    private TinkerStageRules () {
    }

    public static String[] getToolTypeStages(String id) {
        return TOOL_CRAFTING_STAGES.get(id).toArray(new String[0]);
    }

    public static String[] getMaterialStages(String id) {
        return TOOL_MATERIAL_STAGES.get(id).toArray(new String[0]);
    }

    public static String[] getModifierStages(String id) {
        return TOOL_MODIFIER_STAGES.get(id).toArray(new String[0]);
    }

    public static void addGeneralCraftingStage (String stage) {

        GENERAL_CRAFTING_STAGES.add(StageRegistry.register(stage));
    }

    public static void addGeneralPartReplacingStage (String stage) {

        GENERAL_PART_REPLACING_STAGES.add(StageRegistry.register(stage));
    }

    public static void addGeneralPartBuildingStage (String stage) {

        GENERAL_PART_BUILDING_STAGES.add(StageRegistry.register(stage));
    }

    public static void addGeneralModifierStage (String stage) {

        GENERAL_MODIFIER_STAGES.add(StageRegistry.register(stage));
    }

    public static void addToolTypeStage (String stage, String toolType) {

        TOOL_CRAFTING_STAGES.put(toolType, StageRegistry.register(stage));
    }

    public static void addMaterialStage (String stage, String material) {

        TOOL_MATERIAL_STAGES.put(material, StageRegistry.register(stage));
    }

    public static void addModifierStage (String stage, String modifier) {

        TOOL_MODIFIER_STAGES.put(modifier, StageRegistry.register(stage));
    }
}
