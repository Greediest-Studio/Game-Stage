package net.darkhax.gamestages.addons.itemstages.compat.crt;

import java.util.List;

import crafttweaker.IAction;
import net.darkhax.gamestages.addons.itemstages.ItemStages;
import net.minecraft.item.ItemStack;

final class ActionStageModItems implements IAction {

    private final String stage;
    private final String modId;
    private final List<ItemStack> overrides;

    ActionStageModItems (String stage, String modId, List<ItemStack> overrides) {
        this.stage = stage;
        this.modId = modId;
        this.overrides = overrides;
    }

    @Override
    public void apply () {
        if (stage == null || stage.isEmpty() || modId == null || modId.isEmpty()) {
            throw new IllegalArgumentException("Cannot stage a mod without a stage and mod ID");
        }
        ItemStages.ITEM_STAGES.putMod(modId, stage, overrides);
    }

    @Override
    public String describe () {
        return "Staging items from " + modId + " to " + stage + " (" + overrides.size() + " overrides)";
    }
}
