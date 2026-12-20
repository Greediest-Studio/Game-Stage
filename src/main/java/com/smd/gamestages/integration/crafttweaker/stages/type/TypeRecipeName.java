package com.smd.gamestages.integration.crafttweaker.stages.type;

import com.smd.gamestages.integration.crafttweaker.recipestages.Recipes;

public class TypeRecipeName extends TypeBase<String> {
    public TypeRecipeName(String recipeName) {
        super(recipeName);
    }

    @Override
    public void build(String stageName) {
        Recipes.setRecipeStage(stageName, getValue());
    }
}
