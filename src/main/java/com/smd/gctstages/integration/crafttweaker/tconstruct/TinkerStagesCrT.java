package com.smd.gctstages.integration.crafttweaker.tconstruct;

import com.smd.gctstages.integration.tconstruct.TinkerStageRules;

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
        return TinkerStageRules.getToolTypeStages(id);
    }

    @ZenMethod
    public static String[] getMaterialStages(String id) {
        return TinkerStageRules.getMaterialStages(id);
    }

    @ZenMethod
    public static String[] getModifierStages(String id) {
        return TinkerStageRules.getModifierStages(id);
    }

    @ZenMethod
    public static void addGeneralCraftingStage(String stage) {
        TinkerStageRules.addGeneralCraftingStage(stage);
    }

    @ZenMethod
    public static void addGeneralPartReplacingStage(String stage) {
        TinkerStageRules.addGeneralPartReplacingStage(stage);
    }

    @ZenMethod
    public static void addGeneralPartBuildingStage(String stage) {
        TinkerStageRules.addGeneralPartBuildingStage(stage);
    }

    @ZenMethod
    public static void addGeneralModifierStage(String stage) {
        TinkerStageRules.addGeneralModifierStage(stage);
    }

    @ZenMethod
    public static void addToolTypeStage(String stage, String toolType) {
        TinkerStageRules.addToolTypeStage(stage, toolType);
    }

    @ZenMethod
    public static void addMaterialStage(String stage, String material) {
        TinkerStageRules.addMaterialStage(stage, material);
    }

    @ZenMethod
    public static void addModifierStage(String stage, String modifier) {
        TinkerStageRules.addModifierStage(stage, modifier);
    }
}
