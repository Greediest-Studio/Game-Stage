package net.darkhax.gamestages.addons.dimstages.compat.crt;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;
import crafttweaker.annotations.ZenRegister;
import net.darkhax.gamestages.addons.dimstages.DimensionStages;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.DimensionStages")
public class DimensionStagesCrT {

    @ZenMethod
    public static void addDimensionStage (String stage, int id) {

        CraftTweakerAPI.apply(new IAction() {

            @Override
            public void apply () {

                DimensionStages.addDimensionStage(stage, id);
            }

            @Override
            public String describe () {

                return "Dimension " + id + " has been added to stage " + stage;
            }
        });
    }
}
