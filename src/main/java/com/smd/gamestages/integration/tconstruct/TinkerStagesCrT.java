package com.smd.gamestages.integration.tconstruct;

import crafttweaker.annotations.ModOnly;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ModOnly("tconstruct")
@ZenClass("mods.TinkerStages")
public class TinkerStagesCrT {

    @ZenMethod
    public static void addGeneralCraftingStage (String stage) {

        TinkerStageRules.GENERAL_CRAFTING_STAGES.add(stage);
    }

    @ZenMethod
    public static void addGeneralPartReplacingStage (String stage) {

        TinkerStageRules.GENERAL_PART_REPLACING_STAGES.add(stage);
    }

    @ZenMethod
    public static void addGeneralPartBuildingStage (String stage) {

        TinkerStageRules.GENERAL_PART_BUILDING_STAGES.add(stage);
    }

    @ZenMethod
    public static void addGeneralModifierStage (String stage) {

        TinkerStageRules.GENERAL_MODIFIER_STAGES.add(stage);
    }

    @ZenMethod
    public static void addToolTypeStage (String stage, String toolType) {

        TinkerStageRules.TOOL_CRAFTING_STAGES.put(toolType, stage);
    }

    @ZenMethod
    public static void addMaterialStage (String stage, String material) {

        TinkerStageRules.TOOL_MATERIAL_STAGES.put(material, stage);
    }

    @ZenMethod
    public static void addModifierStage (String stage, String modifier) {

        TinkerStageRules.TOOL_MODIFIER_STAGES.put(modifier, stage);
    }
}
