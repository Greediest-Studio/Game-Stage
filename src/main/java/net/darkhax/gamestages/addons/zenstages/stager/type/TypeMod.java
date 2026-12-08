package net.darkhax.gamestages.addons.zenstages.stager.type;

import net.darkhax.gamestages.addons.recipestages.handlers.Recipes;
import com.google.common.collect.Lists;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.mc1120.item.MCItemStack;
import net.darkhax.gamestages.addons.itemstages.compat.crt.ActionAddItemRestriction;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.darkhax.gamestages.addons.zenstages.stager.ZenStager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TypeMod extends TypeBase<String> {
    private boolean stageRecipesWithItems;
    private Map<ResourceLocation, List<IItemStack>> overrides;

    public TypeMod(String modId, boolean stageRecipesWithItems, IIngredient... overrides) {
        super(modId);

        this.overrides = new HashMap<>();

        for (IIngredient override : overrides) {
            for (IItemStack item : override.getItems()) {
                ResourceLocation resourceLocation = new ResourceLocation(item.getDefinition().getId());
                if (this.overrides.containsKey(resourceLocation))
                    this.overrides.get(resourceLocation).add(item);
                else
                    this.overrides.put(resourceLocation, Lists.newArrayList(item));
            }
        }

        this.stageRecipesWithItems = stageRecipesWithItems;
    }

    /**
     * Both true and false for stageRecipesWithItems will result in recipes AND items being staged for the mod ID.
     * When `stageRecipesWithItems == true`, to keep all the logic within a single loop, Item Staging is done
     * individually rather than using `ItemStagesCrT.stageModItems(stageName, getValue())`
     * <p>
     * When `Recipes.setRecipeStageByMod()` is called (when stageRecipesWithItems == false),
     * RecipeStages searches the recipes registry for all recipes under the mod specified.
     * <p>
     * Alternatively, with `stageRecipesWithItems == true`, the output item is passed to `Recipes.setRecipeStage`
     * which results in RecipeStages searching for all recipes that output that item.
     * This causes OTHER MOD's recipes for that item to ALSO get staged.
     * This is ideal when modifying an item's recipes using CraftTweaker for example
     * This behaviour is exactly the same as when calling ZenStages' addIngredient method.
     */
    @Override
    public void build(String stageName) {
        final NonNullList<ItemStack> stacks = NonNullList.create();
        for (final Map.Entry<ResourceLocation, Item> entry : ForgeRegistries.ITEMS.getEntries()) {
            if (getValue().equals(entry.getKey().getNamespace())) {
                final NonNullList<ItemStack> variants = NonNullList.create();
                entry.getValue().getSubItems(CreativeTabs.SEARCH, variants);
                if (variants.isEmpty()) {
                    variants.add(new ItemStack(entry.getValue()));
                }
                stacks.addAll(variants);
            }
        }
        for (final ItemStack stack : stacks) {
            final MCItemStack mcItemStack = MCItemStack.createNonCopy(stack);
            ResourceLocation resourceLocation = new ResourceLocation(mcItemStack.getDefinition().getId());
            if (this.overrides.containsKey(resourceLocation)
                    && this.overrides.get(resourceLocation).stream().anyMatch(iItemStack -> iItemStack.matches(mcItemStack))
            ) continue;

            if (ZenStager.modItemOverrides.containsKey(getValue())
                    && ZenStager.modItemOverrides.get(getValue()).containsKey(resourceLocation)
                    && ZenStager.modItemOverrides.get(getValue()).get(resourceLocation).stream().anyMatch(iItemStack -> iItemStack.matches(mcItemStack))
            ) continue;

            // Stage Item
            CraftTweakerAPI.apply(new ActionAddItemRestriction(stageName, mcItemStack));

            // Stage Item's recipes
            if (stageRecipesWithItems)
                Recipes.setRecipeStage(stageName, mcItemStack);
        }
    }

    @Override
    public void build(String[] stageNames) {
    }

    @Override
    public void buildRecipe(String stageName) {
    }
}
