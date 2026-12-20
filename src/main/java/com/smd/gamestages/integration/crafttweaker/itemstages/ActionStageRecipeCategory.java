package com.smd.gamestages.integration.crafttweaker.itemstages;

import crafttweaker.IAction;
import com.smd.gamestages.integration.jei.itemstages.RecipeCategoryStages;

public class ActionStageRecipeCategory implements IAction {

    private final String stage;
    private final String categoryId;

    public ActionStageRecipeCategory(String stage, String tooltip) {

        this.stage = stage;
        this.categoryId = tooltip;
    }

    @Override
    public void apply () {

        RecipeCategoryStages.add(this.stage, this.categoryId);
    }

    @Override
    public String describe () {

        return "Restring recipe categorie with id \"" + this.categoryId + "\" to stage " + this.stage;
    }
}
