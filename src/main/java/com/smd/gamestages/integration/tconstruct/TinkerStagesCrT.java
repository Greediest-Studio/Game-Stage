package com.smd.gamestages.integration.tconstruct;

import com.smd.gamestages.StageRegistry;

import crafttweaker.annotations.ModOnly;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ModOnly("tconstruct")
@ZenClass("mods.TinkerStages")
public class TinkerStagesCrT {

    @ZenMethod
    public static String[] getToolTypeStages(String id) {
        return TinkerStageRules.TOOL_CRAFTING_STAGES.get(id).toArray(new String[0]);
    }

    @ZenMethod
    public static String[] getMaterialStages(String id) {
        return TinkerStageRules.TOOL_MATERIAL_STAGES.get(id).toArray(new String[0]);
    }

    @ZenMethod
    public static String[] getModifierStages(String id) {
        return TinkerStageRules.TOOL_MODIFIER_STAGES.get(id).toArray(new String[0]);
    }

    @ZenMethod
    public static void addGeneralCraftingStage (String stage) {

        TinkerStageRules.GENERAL_CRAFTING_STAGES.add(StageRegistry.register(stage));
    }

    @ZenMethod
    public static void addGeneralPartReplacingStage (String stage) {

        TinkerStageRules.GENERAL_PART_REPLACING_STAGES.add(StageRegistry.register(stage));
    }

    @ZenMethod
    public static void addGeneralPartBuildingStage (String stage) {

        TinkerStageRules.GENERAL_PART_BUILDING_STAGES.add(StageRegistry.register(stage));
    }

    @ZenMethod
    public static void addGeneralModifierStage (String stage) {

        TinkerStageRules.GENERAL_MODIFIER_STAGES.add(StageRegistry.register(stage));
    }

    @ZenMethod
    public static void addToolTypeStage (String stage, String toolType) {

        TinkerStageRules.TOOL_CRAFTING_STAGES.put(toolType, StageRegistry.register(stage));
    }

    @ZenMethod
    public static void addMaterialStage (String stage, String material) {

        TinkerStageRules.TOOL_MATERIAL_STAGES.put(material, StageRegistry.register(stage));
    }

    @ZenMethod
    public static void addModifierStage (String stage, String modifier) {

        TinkerStageRules.TOOL_MODIFIER_STAGES.put(modifier, StageRegistry.register(stage));
    }
}
