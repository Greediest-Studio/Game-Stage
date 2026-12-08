package net.darkhax.gamestages.addons.zenstages.stager.type;

import net.darkhax.gamestages.addons.recipestages.handlers.Recipes;
import com.google.common.collect.Lists;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.mc1120.item.MCItemStack;
import net.darkhax.gamestages.addons.itemstages.compat.crt.ItemStagesCrT;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.darkhax.gamestages.addons.zenstages.stager.ZenStager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TypeMod extends TypeBase<String> {
    private final boolean stageRecipesWithItems;
    private final Map<ResourceLocation, List<IItemStack>> overrides;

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

    @Override
    public void build(String stageName) {
        final Map<ResourceLocation, List<IItemStack>> globalOverrides = ZenStager.modItemOverrides.getOrDefault(getValue(), Collections.emptyMap());
        final List<IItemStack> itemOverrides = new ArrayList<>();
        overrides.values().forEach(itemOverrides::addAll);
        globalOverrides.values().forEach(itemOverrides::addAll);
        ItemStagesCrT.stageModItems(stageName, getValue(), itemOverrides);

        if (!stageRecipesWithItems) {
            return;
        }

        for (final Map.Entry<ResourceLocation, Item> entry : ForgeRegistries.ITEMS.getEntries()) {
            if (!getValue().equals(entry.getKey().getNamespace())) {
                continue;
            }

            final NonNullList<ItemStack> variants = NonNullList.create();
            entry.getValue().getSubItems(CreativeTabs.SEARCH, variants);
            if (variants.isEmpty()) {
                variants.add(new ItemStack(entry.getValue()));
            }

            final List<IItemStack> local = overrides.getOrDefault(entry.getKey(), Collections.emptyList());
            final List<IItemStack> global = globalOverrides.getOrDefault(entry.getKey(), Collections.emptyList());
            for (final ItemStack stack : variants) {
                final MCItemStack output = MCItemStack.createNonCopy(stack);
                if (local.stream().noneMatch(override -> override.matches(output))
                        && global.stream().noneMatch(override -> override.matches(output))) {
                    Recipes.setRecipeStage(stageName, output);
                }
            }
        }
    }

    @Override
    public void build(String[] stageNames) {
    }

    @Override
    public void buildRecipe(String stageName) {
    }
}
