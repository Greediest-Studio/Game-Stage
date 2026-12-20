package com.smd.gamestages.integration.crafttweaker.dimstages;

import com.smd.gamestages.core.dimstages.DimensionStages;
import crafttweaker.IAction;

public final class ActionAddDimensionStage implements IAction {

    private final String stage;
    private final int dimension;

    public ActionAddDimensionStage(String stage, int dimension) {
        this.stage = stage;
        this.dimension = dimension;
    }

    @Override
    public void apply() {
        DimensionStages.addDimensionStage(stage, dimension);
    }

    @Override
    public String describe() {
        return "Dimension " + dimension + " has been added to stage " + stage;
    }
}
