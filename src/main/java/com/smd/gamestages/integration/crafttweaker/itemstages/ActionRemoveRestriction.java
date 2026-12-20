package com.smd.gamestages.integration.crafttweaker.itemstages;

import crafttweaker.api.item.IIngredient;
import com.smd.gamestages.core.itemstages.ItemStages;
import net.minecraft.item.ItemStack;

public class ActionRemoveRestriction extends ActionItemStage {

    public ActionRemoveRestriction(IIngredient restricted) {

        super(restricted);
    }

    @Override
    public void apply () {

        this.validateRestrictedStacks();

        for (final ItemStack stack : this.getRestrictedItems()) {

            ItemStages.ITEM_STAGES.remove(stack);
        }
    }

    @Override
    public String describe () {

        return "Removing item stage for " + this.describeRestrictedStacks();
    }
}
