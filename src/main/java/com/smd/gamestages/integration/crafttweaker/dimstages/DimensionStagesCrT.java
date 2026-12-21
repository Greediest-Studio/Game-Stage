package com.smd.gamestages.integration.crafttweaker.dimstages;

import com.smd.gamestages.core.dimstages.DimensionStages;
import com.smd.gamestages.integration.crafttweaker.ScriptAction;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.DimensionStages")
public class DimensionStagesCrT {

    @ZenMethod
    public static String getStage(int dimension) {
        return DimensionStages.getStage(dimension);
    }

    @ZenMethod
    public static void addDimensionStage (String stage, int id) {

        ScriptAction.apply("Dimension " + id + " has been added to stage " + stage,
                () -> DimensionStages.addDimensionStage(stage, id));
    }
}
