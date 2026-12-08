package net.darkhax.gamestages.addons.recipestages;

import java.util.ArrayList;
import java.util.List;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;
import crafttweaker.mc1120.events.ActionApplyEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class RecipeStages {

    public static final List<IAction> LATE_ADDITIONS = new ArrayList<>();
    public static final List<IAction> LATE_REMOVALS = new ArrayList<>();

    public static void register () {

        MinecraftForge.EVENT_BUS.register(new RecipeStages());
    }

    @SubscribeEvent
    public void onActionApply (ActionApplyEvent.Post event) {

        try {
            LATE_REMOVALS.forEach(CraftTweakerAPI::apply);
            LATE_ADDITIONS.forEach(CraftTweakerAPI::apply);
        }
        catch (RuntimeException exception) {
            CraftTweakerAPI.logError("Problems while loading RecipeStages scripts!", exception);
        }
        finally {
            LATE_REMOVALS.clear();
            LATE_ADDITIONS.clear();
        }
    }
}
