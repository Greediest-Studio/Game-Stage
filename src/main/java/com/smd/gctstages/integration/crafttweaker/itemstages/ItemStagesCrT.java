package com.smd.gctstages.integration.crafttweaker.itemstages;

import com.smd.gctstages.StageRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.function.Consumer;

import com.smd.gctstages.core.itemstages.ItemStages;
import com.smd.gctstages.integration.crafttweaker.ScriptAction;
import com.smd.gctstages.integration.jei.itemstages.RecipeCategoryStages;
import com.smd.gctstages.util.StackUtils;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.enchantments.IEnchantment;
import crafttweaker.api.enchantments.IEnchantmentDefinition;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.liquid.ILiquidStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidUtil;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ItemStages")
public class ItemStagesCrT {

    @ZenMethod
    public static String getStage(IItemStack item) {
        return ItemStages.getStage(CraftTweakerMC.getItemStack(item));
    }

    @ZenMethod
    public static boolean isStaged(IItemStack item) {
        return getStage(item) != null;
    }

    @ZenMethod
    public static String getModStage(String modId) {
        return ItemStages.ITEM_STAGES.getModStage(modId);
    }

    @ZenMethod
    public static String[] getLiquidStages(ILiquidStack liquid) {
        return ItemStages.FLUID_STAGES.entries().stream()
                .filter(entry -> entry.getValue().isFluidEqual(CraftTweakerMC.getLiquidStack(liquid)))
                .map(Map.Entry::getKey).distinct().toArray(String[]::new);
    }

    @ZenMethod
    public static void addItemStage (String stage, IIngredient input) {

        applyToStacks(input, "Adding to item stage " + stage + ". ", stacks -> {
            if (stage.isEmpty()) {
                throw new IllegalArgumentException("Empty stage name for this entry!");
            }
            validateStacks(stacks);
            for (ItemStack stack : stacks) {
                ItemStages.ITEM_STAGES.put(stack, stage);
            }
        });
    }

    @ZenMethod
    public static void removeItemStage (IIngredient input) {

        applyToStacks(input, "Removing item stage for ", stacks -> {
            validateStacks(stacks);
            for (ItemStack stack : stacks) {
                ItemStages.ITEM_STAGES.remove(stack);
            }
        });
    }

    @ZenMethod
    public static void stageModItems (String stage, String modid) {

        stageModItems(stage, modid, new IItemStack[0]);
    }

    @ZenMethod
    public static void stageModItems (String stage, String modid, IItemStack[] overrides) {

        final List<ItemStack> stacks = new ArrayList<>();
        for (final IItemStack override : overrides) {
            final ItemStack stack = CraftTweakerMC.getItemStack(override);
            if (!stack.isEmpty()) {
                stacks.add(stack.copy());
            }
        }
        ScriptAction.apply("Staging items from " + modid + " to " + stage + " (" + stacks.size() + " overrides)", () -> {
            if (stage == null || stage.isEmpty() || modid == null || modid.isEmpty()) {
                throw new IllegalArgumentException("Cannot stage a mod without a stage and mod ID");
            }
            ItemStages.ITEM_STAGES.putMod(modid, stage, stacks);
        });
    }

    @ZenMethod
    public static void stageLiquidAndBucket (String stage, ILiquidStack stack) {

        stageLiquid(stage, stack, true);
    }

    @ZenMethod
    public static void stageLiquid (String stage, ILiquidStack stack) {

        stageLiquid(stage, stack, false);
    }

    @ZenMethod
    public static void stageEnchant (String stage, IEnchantmentDefinition enchantment) {

        ScriptAction.apply(() -> "Staging enchant " + enchantment.getName() + " to " + stage, () -> {
            if (enchantment == null) {
                throw new IllegalArgumentException("Could not stage null enchantment");
            }
            for (int level = enchantment.getMinLevel(); level <= enchantment.getMaxLevel(); level++) {
                EnchantmentData data = new EnchantmentData((Enchantment) enchantment.getInternal(), level);
                ItemStages.stageEnchantment(stage, data);
            }
        });
    }

    @ZenMethod
    public static void stageEnchantByLevel (String stage, IEnchantment enchantmentDefinition) {

        ScriptAction.apply(() -> "Staging enchant by level " + enchantmentDefinition.displayName() + " to " + stage, () -> {
            if (enchantmentDefinition == null) {
                throw new IllegalArgumentException("Could not stage null enchantment");
            }
            Enchantment enchantment = (Enchantment) enchantmentDefinition.getDefinition().getInternal();
            ItemStages.stageEnchantment(stage, new EnchantmentData(enchantment, enchantmentDefinition.getLevel()));
        });
    }

    @ZenMethod
    public static void setUnfamiliarName (String name, IIngredient input) {

        applyToStacks(input, "Renaming staged items ", stacks -> {
            for (ItemStack stack : stacks) {
                ItemStages.CUSTOM_NAMES.put(stack, name);
            }
        });
    }

    @ZenMethod
    public static void stageTooltip (String stage, String tip) {

        ScriptAction.apply("Restricting tooltips that start with \"" + tip + "\" to stage " + stage,
                () -> ItemStages.tooltipStages.put(StageRegistry.register(stage), tip));
    }

    @ZenMethod
    public static void stageRecipeCategory (String stage, String category) {

        ScriptAction.apply("Restricting recipe category with ID \"" + category + "\" to stage " + stage,
                () -> RecipeCategoryStages.add(stage, category));
    }

    private static void stageLiquid(String stage, ILiquidStack stack, boolean stageBucket) {
        ScriptAction.apply(() -> "Staging fluid " + stack.getName() + " to " + stage, () -> {
            if (stack == null) {
                throw new IllegalArgumentException("Could not stage null liquid");
            }
            ItemStages.FLUID_STAGES.put(StageRegistry.register(stage), CraftTweakerMC.getLiquidStack(stack));
            if (stageBucket) {
                ItemStack bucket = FluidUtil.getFilledBucket(CraftTweakerMC.getLiquidStack(stack));
                if (!bucket.isEmpty()) {
                    ItemStages.ITEM_STAGES.put(bucket, stage);
                }
            }
        });
    }

    private static void applyToStacks(IIngredient input, String description, Consumer<ItemStack[]> operation) {
        ItemStack[] stacks = CraftTweakerMC.getItemStacks(input.getItems());
        ScriptAction.apply(() -> description + describeStacks(stacks), () -> operation.accept(stacks));
    }

    private static String describeStacks(ItemStack[] stacks) {
        if (stacks.length == 1) {
            return describeStack(stacks[0]);
        }
        String lineSeparator = System.lineSeparator();
        StringJoiner joiner = new StringJoiner(lineSeparator);
        for (ItemStack stack : stacks) {
            joiner.add(describeStack(stack));
        }
        return stacks.length + " entries: " + lineSeparator + joiner;
    }

    private static String describeStack(ItemStack stack) {
        return String.format("%s - %s:%d%s", stack.getDisplayName(), StackUtils.getStackIdentifier(stack),
                stack.getMetadata(), stack.hasTagCompound() ? stack.getTagCompound().toString() : "");
    }

    private static void validateStacks(ItemStack[] stacks) {
        if (stacks.length == 0) {
            throw new IllegalArgumentException("No items or blocks found for this entry!");
        }
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                throw new IllegalArgumentException("Entry contains an empty/air stack!");
            }
        }
    }

    private static void batch(String description, IIngredient[] inputs, Consumer<List<ItemStack>> action) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < inputs.length; i++) {
            int before = stacks.size();
            if (inputs[i] != null) {
                for (ItemStack stack : CraftTweakerMC.getItemStacks(inputs[i].getItems())) {
                    if (!stack.isEmpty()) stacks.add(stack);
                }
            }
            if (before == stacks.size()) crafttweaker.CraftTweakerAPI.logWarning(description + " missing input at index " + i);
        }
        if (!stacks.isEmpty()) ScriptAction.apply(description + " (" + stacks.size() + " stacks)", () -> action.accept(stacks));
    }

    @ZenMethod
    public static void addItemStages(String stage, IIngredient[] inputs) {
        batch("Staging items for " + stage, inputs, stacks -> ItemStages.ITEM_STAGES.putAll(stacks, stage));
    }

    @ZenMethod
    public static void restageItem(String stage, IIngredient input) {
        restageItems(stage, new IIngredient[]{input});
    }

    @ZenMethod
    public static void restageItems(String stage, IIngredient[] inputs) {
        batch("Restaging items for " + stage, inputs, stacks -> {
            String name = StageRegistry.validate(stage);
            stacks.forEach(ItemStages.ITEM_STAGES::remove);
            ItemStages.ITEM_STAGES.putAll(stacks, name);
        });
    }

    @ZenMethod
    public static void removeItemStages(IIngredient[] inputs) {
        batch("Removing explicit stages", inputs, stacks -> stacks.forEach(ItemStages.ITEM_STAGES::remove));
    }

    @ZenMethod
    public static void unstageItem(IIngredient input) {
        unstageItems(new IIngredient[]{input});
    }

    @ZenMethod
    public static void unstageItems(IIngredient[] inputs) {
        batch("Unstaging items", inputs, stacks -> stacks.forEach(ItemStages.ITEM_STAGES::unstage));
    }

    @ZenMethod
    public static void excludeModItem(IIngredient input) {
        excludeModItems(new IIngredient[]{input});
    }

    @ZenMethod
    public static void excludeModItems(IIngredient[] inputs) {
        batch("Excluding mod items", inputs, stacks -> stacks.forEach(ItemStages.ITEM_STAGES::excludeMod));
    }

    @ZenMethod
    public static void stageModItems(String stage, String[] modIds) {
        ScriptAction.apply("Staging " + modIds.length + " mods for " + stage, () -> {
            for (String id : modIds) {
                if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("Missing mod ID");
                ItemStages.ITEM_STAGES.putMod(id, stage, java.util.Collections.emptyList());
            }
        });
    }

    @ZenMethod
    public static void stageLiquids(String stage, ILiquidStack[] liquids) {
        ScriptAction.apply("Staging " + liquids.length + " fluids for " + stage, () -> {
            String name = StageRegistry.register(stage);
            for (int i = 0; i < liquids.length; i++) {
                if (liquids[i] == null) {
                    crafttweaker.CraftTweakerAPI.logWarning("Missing liquid for " + stage + " at index " + i);
                    continue;
                }
                ItemStages.FLUID_STAGES.put(name, CraftTweakerMC.getLiquidStack(liquids[i]));
            }
        });
    }
}
