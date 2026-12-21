package com.smd.gamestages.integration.crafttweaker.effectstages;

import com.smd.gamestages.core.effectstages.EffectStages;
import com.smd.gamestages.integration.crafttweaker.ScriptAction;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.potions.IPotion;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.EffectStages")
public final class EffectStagesCrT {
    private EffectStagesCrT() {}

    @ZenMethod
    public static void addEffectStage(String stage, IPotion effect) {
        ResourceLocation id = resolve(effect);
        ScriptAction.apply("Restricting effect " + id + " to stage " + stage,
                () -> EffectStages.addEffectStage(stage, id));
    }

    @ZenMethod
    public static String getStage(IPotion effect) {
        return EffectStages.getStage(resolve(effect));
    }

    private static ResourceLocation resolve(IPotion effect) {
        Potion potion = CraftTweakerMC.getPotion(effect);
        if (potion == null || potion.getRegistryName() == null) {
            throw new IllegalArgumentException("Expected a registered potion effect");
        }
        return potion.getRegistryName();
    }
}
