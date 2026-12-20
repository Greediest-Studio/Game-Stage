package com.smd.gamestages.integration.crafttweaker.orestages;

import crafttweaker.IAction;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import com.smd.gamestages.core.orestages.OreTiersAPI;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ActionAddReplacement implements IAction {

    private final String stage;
    private final List<IBlockState> originals;
    private final List<IBlockState> replacements;
    private final boolean allowDefaultDrop;

    public ActionAddReplacement(String stage, String original, String replacement, boolean defDrop) {
        this(stage, OreTiersAPI.getReplacementStates(original), OreTiersAPI.getReplacementStates(replacement), defDrop);
    }

    public ActionAddReplacement(String stage, IIngredient original, boolean defDrop) {
        this(stage, original, null, defDrop);
    }

    public ActionAddReplacement(String stage, IIngredient original, IItemStack replacement, boolean defDrop) {
        this(stage, getStatesFromIngredient(original),
                replacement == null ? Collections.singletonList(Blocks.STONE.getDefaultState())
                        : OreTiersAPI.getReplacementStates(CraftTweakerMC.getItemStack(replacement)), defDrop);
    }

    public ActionAddReplacement(String stage, List<IBlockState> originals, List<IBlockState> replacements, boolean defDrop) {
        this.stage = stage;
        this.originals = originals;
        this.replacements = replacements;
        this.allowDefaultDrop = defDrop;
    }

    @Override
    public void apply() {
        OreTiersAPI.addReplacements(this.stage, this.originals, this.replacements, this.allowDefaultDrop);
    }

    @Override
    public String describe() {
        return String.format("Adding a replacement for stage %s. %s will become %s", this.stage, listToString(this.originals), listToString(this.replacements));
    }

    private static String listToString(List<?> list) {
        return list.stream().map(Object::toString).collect(Collectors.joining(", "));
    }

    private static List<IBlockState> getStatesFromIngredient(IIngredient original) {
        final List<IBlockState> states = new ArrayList<>();
        if (original != null) {
            for (final ItemStack stack : CraftTweakerMC.getItemStacks(original.getItems())) {

                states.addAll(OreTiersAPI.getReplacementStates(stack));
            }
        }
        return states;
    }
}
