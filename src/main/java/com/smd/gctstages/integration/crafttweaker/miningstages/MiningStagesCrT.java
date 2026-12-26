package com.smd.gctstages.integration.crafttweaker.miningstages;

import com.smd.gctstages.core.miningstages.MiningStagesAPI;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.MiningStages")
public class MiningStagesCrT {

    @ZenMethod
    public static void addHarvestLevelStage(String stage, int level) {
        MiningStagesAPI.addHarvestLevelStage(stage, level);
    }

    @ZenMethod
    public static String[] getHarvestLevelStages(int level) {
        return MiningStagesAPI.getHarvestLevelStages(level);
    }
}
