package com.smd.gamestages.integration.jei.recipestages;


import com.smd.gamestages.core.recipestages.RecipeStage;
import mezz.jei.api.recipe.*;

public class StagedRecipeFactory implements IRecipeWrapperFactory<RecipeStage> {

    @Override
    public IRecipeWrapper getRecipeWrapper(RecipeStage recipe) {
        if(recipe.isShapeless()){
            return new StagedRecipeWrapperShapeless(JEIPlugin.jeiHelpers, recipe);
        }else{
            return new StagedRecipeWrapperShaped(JEIPlugin.jeiHelpers, recipe);
        }
    }
}
