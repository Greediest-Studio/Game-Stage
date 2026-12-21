package com.smd.gctstages.integration.crafttweaker.orestages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import com.smd.gctstages.core.orestages.OreTiersAPI;
import com.smd.gctstages.integration.crafttweaker.ScriptAction;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.orestages.OreStages")
public class OreTiersCrT {

    @ZenMethod
    public static void addReplacement(String stage, IIngredient original) {
        stageReplacement(stage, original, null, false);
    }

    @ZenMethod
    public static void addReplacement(String stage, IIngredient original, IItemStack replacement) {
        stageReplacement(stage, original, replacement, false);
    }

    @ZenMethod
    public static void addReplacementById(String stage, String original, String replacement) {
        stageReplacementById(stage, original, replacement, false);
    }

    @ZenMethod
    public static void addNonDefaultingReplacement(String stage, IIngredient original) {
        stageReplacement(stage, original, null, true);
    }

    @ZenMethod
    public static void addNonDefaultingReplacement(String stage, IIngredient original, IItemStack replacement) {
        stageReplacement(stage, original, replacement, true);
    }

    @ZenMethod
    public static void addNonDefaultingReplacementById(String stage, String original, String replacement) {
        stageReplacementById(stage, original, replacement, true);
    }

    public static void stageReplacement(String stage, IIngredient original, @Nullable IItemStack replacement,
                                        boolean nonDefaulting) {
        List<IBlockState> originals = new ArrayList<>();
        if (original != null) {
            for (ItemStack stack : CraftTweakerMC.getItemStacks(original.getItems())) {
                originals.addAll(OreTiersAPI.getReplacementStates(stack));
            }
        }
        List<IBlockState> replacements = replacement == null ? Collections.singletonList(Blocks.STONE.getDefaultState())
                : OreTiersAPI.getReplacementStates(CraftTweakerMC.getItemStack(replacement));
        submitReplacement(stage, originals, replacements, nonDefaulting);
    }

    private static void stageReplacementById(String stage, String original, String replacement, boolean nonDefaulting) {
        submitReplacement(stage, OreTiersAPI.getReplacementStates(original), OreTiersAPI.getReplacementStates(replacement),
                nonDefaulting);
    }

    private static void submitReplacement(String stage, List<IBlockState> originals, List<IBlockState> replacements,
                                          boolean nonDefaulting) {
        ScriptAction.apply(() -> String.format("Adding a replacement for stage %s. %s will become %s",
                        stage, describeStates(originals), describeStates(replacements)),
                () -> OreTiersAPI.addReplacements(stage, originals, replacements, nonDefaulting));
    }

    private static String describeStates(List<IBlockState> states) {
        return states.stream().map(Object::toString).collect(Collectors.joining(", "));
    }

    @ZenMethod
    public static void addReplacements(String stage, IIngredient[] inputs, IItemStack replacement) {
        List<IBlockState> states = new ArrayList<>();
        for (int i = 0; i < inputs.length; i++) {
            int before = states.size();
            if (inputs[i] != null) {
                for (ItemStack stack : CraftTweakerMC.getItemStacks(inputs[i].getItems())) {
                    states.addAll(OreTiersAPI.getReplacementStates(stack));
                }
            }
            if (before == states.size()) crafttweaker.CraftTweakerAPI.logWarning("No blocks for " + stage + " at index " + i);
        }
        if (states.isEmpty()) return;
        List<IBlockState> targets = OreTiersAPI.getReplacementStates(CraftTweakerMC.getItemStack(replacement));
        ScriptAction.apply("Replacing " + states.size() + " block states for " + stage,
                () -> OreTiersAPI.addReplacements(stage, states, targets, false));
    }
}
