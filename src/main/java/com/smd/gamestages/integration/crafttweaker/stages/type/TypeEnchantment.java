package com.smd.gamestages.integration.crafttweaker.stages.type;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.api.enchantments.IEnchantment;
import com.smd.gamestages.integration.crafttweaker.itemstages.ItemStagesCrT;

public class TypeEnchantment extends TypeBase<IEnchantment> {
    public TypeEnchantment(IEnchantment enchantment) {
        super(enchantment);
    }

    @Override
    public void build(String stageName) {
        try {
            ItemStagesCrT.stageEnchantByLevel(stageName, getValue());
        } catch (Exception err) {
            CraftTweakerAPI.logError(String.format("[Stage] Failed to stage %s to stage %s.", this.getValue().displayName(), stageName), err);
        }
    }
}
