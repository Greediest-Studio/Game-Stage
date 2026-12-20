package com.smd.gamestages.integration.crafttweaker.stages;

import com.smd.gamestages.integration.crafttweaker.dimstages.ActionAddDimensionStage;
import com.smd.gamestages.integration.crafttweaker.mobstages.ActionAddEntityStage;
import com.smd.gamestages.integration.crafttweaker.orestages.ActionAddReplacement;
import com.smd.gamestages.integration.crafttweaker.recipestages.Recipes;
import com.smd.gamestages.integration.crafttweaker.stages.type.*;
import com.smd.gamestages.integration.crafttweaker.stages.type.enums.TinkerType;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.enchantments.IEnchantment;
import crafttweaker.api.enchantments.IEnchantmentDefinition;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.liquid.ILiquidStack;
import crafttweaker.mc1120.oredict.MCOreDictEntry;
import net.minecraftforge.fml.common.Loader;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ZenRegister
@ZenClass("mods.zenstages.Stage")
public class Stage {
    private final String stage;
    private final List<TypeBase<?>> stagedEntries = new ArrayList<>();
    private final List<String> containers = new ArrayList<>();
    private final List<String> packages = new ArrayList<>();
    private final List<String> recipeRegexes = new ArrayList<>();

    Stage(String stage) {
        this.stage = stage;
    }

    @ZenGetter("stage")
    public String getStage() {
        return stage;
    }

    @ZenGetter("recipeRegex")
    public String getRecipeRegex() {
        return String.format(RecipeNames.craftTweakerRegex, RecipeNames.formatStage(this), ".*");
    }

    List<ILiquidStack> getStagedLiquids() {
        List<TypeIngredient> stagedIngredients = filterEntries(TypeIngredient.class);
        List<ILiquidStack> stackList = new ArrayList<>();

        for (TypeIngredient stagedIngredientEntry : stagedIngredients) {
            IIngredient ingredient = stagedIngredientEntry.getValue();
            if (ingredient instanceof ILiquidStack) {
                stackList.add((ILiquidStack) ingredient);
            }
        }

        return stackList;
    }

    Stage getRecipeNameStage(String recipeName) {
        return getStage(TypeRecipeName.class, recipeName);
    }

    Stage getDimensionStage(int dimension) {
        return getRegistrationStage(RuleKind.DIMENSION, dimension);
    }

    Stage getMobStage(String mobName) {
        return getRegistrationStage(RuleKind.MOB, mobName);
    }

    Stage getModStage(String modId) {
        return getStage(TypeMod.class, modId);
    }

    Stage getTiCMaterialStage(String material) {
        return getStage(TypeTinker.class, material);
    }

    Stage getTiCToolStage(String toolName) {
        return getStage(TypeTinker.class, toolName);
    }

    boolean isIngredientStaged(IIngredient ingredient) {
        return this.getIngredientStage(ingredient) != null;
    }

    @ZenMethod
    public boolean isCustomStaged(String slug, String value) {
        return StageScriptSupport.getCustomTypeByValue(ZenStager.filterCustomByStage(this, slug), value) != null;
    }

    @ZenMethod
    public boolean isCustomStaged(String slug, String[] values) {
        return StageScriptSupport.getCustomTypeByValue(ZenStager.filterCustomByStage(this, slug), values) != null;
    }

    @ZenMethod
    public boolean isCustomStaged(String slug, int value) {
        return StageScriptSupport.getCustomTypeByValue(ZenStager.filterCustomByStage(this, slug), value) != null;
    }

    @ZenMethod
    public boolean isCustomStaged(String slug, int[] values) {
        return StageScriptSupport.getCustomTypeByValue(ZenStager.filterCustomByStage(this, slug), values) != null;
    }

    @ZenMethod
    public boolean isCustomStaged(String slug, IIngredient value) {
        return StageScriptSupport.getCustomTypeByValue(ZenStager.filterCustomByStage(this, slug), value) != null;
    }

    @ZenMethod
    public boolean isCustomStaged(String slug, IIngredient[] values) {
        return StageScriptSupport.getCustomTypeByValue(ZenStager.filterCustomByStage(this, slug), values) != null;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addIngredient(IIngredient ingredient, @Optional(valueBoolean = true) boolean recipeStage) {
        if (ingredient == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Ingredient can not be null!", getStage()));

            return this;
        }
        this.stagedEntries.add(new TypeIngredient(ingredient, recipeStage));

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addIngredients(IIngredient[] ingredients, @Optional(valueBoolean = true) boolean recipeStage) {
        if (ingredients == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Ingredients can not be null!", getStage()));

            return this;
        }
        for (IIngredient ingredient : ingredients) {
            addIngredient(ingredient, recipeStage);
        }

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addEnchantment(IEnchantmentDefinition enchantmentDefinition) {
        if (enchantmentDefinition == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] EnchantmentDefinition can not be null!", getStage()));

            return this;
        }
        this.stagedEntries.add(new TypeEnchantmentDefinition(enchantmentDefinition));

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addEnchantments(IEnchantmentDefinition[] enchantmentDefinitions) {
        if (enchantmentDefinitions == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Enchantment can not be null!", getStage()));

            return this;
        }
        for (IEnchantmentDefinition enchantmentDefinition : enchantmentDefinitions) {
            addEnchantment(enchantmentDefinition);
        }

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addEnchantmentByLevel(IEnchantment enchantment) {
        if (enchantment == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Enchantment can not be null!", getStage()));

            return this;
        }
        this.stagedEntries.add(new TypeEnchantment(enchantment));

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addEnchantmentsByLevel(IEnchantment[] enchantments) {
        if (enchantments == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Enchantment can not be null!", getStage()));

            return this;
        }
        for (IEnchantment enchantment : enchantments) {
            addEnchantmentByLevel(enchantment);
        }

        return this;
    }

    @ZenMethod
    public Stage addIngredientOverride(IIngredient ingredient, @Optional(valueBoolean = true) boolean recipeStage) {
        if (ingredient == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Ingredient can not be null!", getStage()));

            return this;
        }
        if (ZenStager.stagingOverrides.contains(ingredient)) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Failed to add override for %s as it's already been told to override!", getStage(), ingredient.toString()));
        }
        this.stagedEntries.add(new TypeIngredientOverride(ingredient, recipeStage));

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addModId(String modId, @Optional(valueBoolean = false) boolean stageRecipesWithItems, @Optional IIngredient... overrides) {
        if (!Loader.isModLoaded(modId)) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Failed to add `%s` as the mod is not even loaded?", getStage(), modId));

            return this;
        }
        this.stagedEntries.add(new TypeMod(modId, stageRecipesWithItems, overrides));

        return this;
    }

    @ZenMethod
    public Stage addModId(String[] modIds, @Optional(valueBoolean = false) boolean stageRecipesWithItems) {
        for (String modId : modIds) {
            addModId(modId, stageRecipesWithItems);
        }

        return this;
    }

    @ZenMethod
    public Stage addLiquid(ILiquidStack liquidStack) {
        addIngredient(liquidStack, false);

        return this;
    }

    @ZenMethod
    public Stage addLiquids(ILiquidStack[] liquidStacks) {
        addIngredients(liquidStacks, false);

        return this;
    }

    @ZenMethod
    public Stage addDimension(int dimension) {
        addRegistration(RuleKind.DIMENSION, dimension, () -> new ActionAddDimensionStage(stage, dimension));

        return this;
    }

    @SuppressWarnings("UnusedReturnValue")
    Stage addContainer(String container) {
        containers.add(container);

        return this;
    }

    @SuppressWarnings("UnusedReturnValue")
    Stage addPackage(String packageName) {
        packages.add(packageName);

        return this;
    }

    @ZenMethod
    public Stage addRecipeName(String recipeName) {
        if (StageScriptSupport.validateRecipeName(recipeName) == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Recipe name `%s` is not valid! Example: minecraft:boat", getStage(), recipeName));

            return this;
        }
        this.stagedEntries.add(new TypeRecipeName(recipeName));

        return this;
    }

    @ZenMethod
    public Stage addRecipeRegex(String recipeRegex) {
        recipeRegexes.add(recipeRegex);

        return this;
    }

    @ZenMethod
    public Stage addMobs(String[] mobNames) {
        for (String mobName : mobNames) {
            addMob(mobName);
        }

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addMob(String mobName) {
        addRegistration(RuleKind.MOB, mobName, () -> new ActionAddEntityStage(stage, mobName));

        return this;
    }

    @ZenMethod
    public Stage addMobs(String[] mobNames, int dimension) {
        for (String mobName : mobNames) {
            addMob(mobName, dimension);
        }

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addMob(String mobName, int dimensionId) {
        addRegistration(RuleKind.MOB, mobName, () -> new ActionAddEntityStage(stage, mobName, dimensionId));

        return this;
    }

    @ZenMethod
    public Stage addTiCMaterials(String[] materialNames) {
        for (String materialName : materialNames) {
            addTiCMaterial(materialName);
        }

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addTiCMaterial(String materialName) {
        this.stagedEntries.add(new TypeTinker(TinkerType.MATERIAL, materialName));

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addTiCModifier(String modifierName) {
        this.stagedEntries.add(new TypeTinker(TinkerType.MODIFIER, modifierName));

        return this;
    }

    @ZenMethod
    public Stage addTiCModifier(String modifierNames[]) {
        for (String modifierName : modifierNames) {
            addTiCModifier(modifierName);
        }

        return this;
    }

    @ZenMethod
    public Stage addTiCToolTypes(String[] toolTypes) {
        for (String toolType : toolTypes) {
            addTiCToolType(toolType);
        }

        return this;
    }

    @ZenMethod
    @SuppressWarnings("UnusedReturnValue")
    public Stage addTiCToolType(String toolType) {
        this.stagedEntries.add(new TypeTinker(TinkerType.TOOL, toolType));

        return this;
    }

    @ZenMethod
    public Stage addOreReplacement(IIngredient blockToHide, @Optional(valueBoolean = false) boolean isNonDefaulting) {
        if (blockToHide == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Ore can not be null!", this.getStage()));

            return this;
        }

        addRegistration(RuleKind.ORE_INGREDIENT, blockToHide,
                () -> new ActionAddReplacement(stage, blockToHide, isNonDefaulting));

        return this;
    }

    @ZenMethod
    public Stage addOreReplacement(IIngredient blockToHide, IItemStack blockToShow, @Optional(valueBoolean = false) boolean isNonDefaulting) {
        if (blockToHide == null || blockToShow == null) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Ore can not be null!", getStage()));

            return this;
        }

        addRegistration(RuleKind.ORE_INGREDIENT, blockToHide,
                () -> new ActionAddReplacement(stage, blockToHide, blockToShow, isNonDefaulting));

        return this;
    }

    @ZenMethod
    public Stage addOreReplacement(String original, String replacement) {
        if (original == null || original.length() < 1 || replacement == null || replacement.length() < 1) {
            CraftTweakerAPI.logError(String.format("[Stage %s] Ore original or replacement can not be null or empty!", getStage()));

            return this;
        }
        addRegistration(RuleKind.ORE_ID, original, () -> new ActionAddReplacement(stage, original, replacement, true));

        return this;
    }

    List<String> containers() {
        return containers;
    }

    List<String> packages() {
        return packages;
    }

    void validateDependencies() {
        for (TypeBase<?> entry : stagedEntries) {
            if (entry instanceof TypeTinker) {
                requireMod("tconstruct");
            }
        }
    }

    private void requireMod(String modId) {
        if (!Loader.isModLoaded(modId)) {
            throw new IllegalStateException("[ZenStages] Stage '" + getStage() + "' requires the mod '" + modId + "'. No ZenStages rules were applied.");
        }
    }

    void build() {
        for (TypeBase<?> entry : stagedEntries) {
            entry.build(stage);
        }
    }

    void buildRecipe() {
        recipeRegexes.forEach(regex -> Recipes.setRecipeStageByRegex(stage, regex));
    }

    private <T> void addRegistration(RuleKind kind, T value, Supplier<IAction> action) {
        stagedEntries.add(new RuleRegistration<>(kind, value, action));
    }

    private Stage getRegistrationStage(RuleKind kind, Object value) {
        return registrationValues(kind).anyMatch(registered -> Objects.equals(registered, value)) ? this : null;
    }

    Stream<?> registrationValues(RuleKind kind) {
        return stagedEntries.stream()
                .filter(entry -> entry instanceof RuleRegistration)
                .map(entry -> (RuleRegistration<?>) entry)
                .filter(entry -> entry.kind == kind)
                .map(RuleRegistration::getValue);
    }

    enum RuleKind {
        DIMENSION, MOB, ORE_INGREDIENT, ORE_ID
    }

    private static final class RuleRegistration<T> extends TypeBase<T> {
        private final RuleKind kind;
        private final Supplier<IAction> action;

        private RuleRegistration(RuleKind kind, T value, Supplier<IAction> action) {
            super(value);
            this.kind = kind;
            this.action = action;
        }

        @Override
        public void build(String stageName) {
            CraftTweakerAPI.apply(action.get());
        }
    }

    /**
     * Filter the Staged Entries by the class given.
     */
    <T> List<T> filterEntries(Class<T> clazz) {
        return stagedEntries.stream().filter(clazz::isInstance).map(clazz::cast).collect(Collectors.toList());
    }

    /**
     * Return the Stage in that the Value is Staged in.
     */
    @SuppressWarnings("unchecked")
    <T extends TypeBase, R> Stage getStage(Class<T> clazz, R value) {
        return this.filterEntries(clazz).stream()
                .filter(t -> t.isStaged(value))
                .collect(Collectors.toSet())
                .size() > 0 ? this : null;
    }

    /**
     * Get the Stage of what an IIngredient is in.
     */
    private Stage getIngredientStage(IIngredient testIngredient) {
        List<TypeIngredient> stagedIngredients = filterEntries(TypeIngredient.class);

        for (TypeIngredient stagedIngredientEntry : stagedIngredients) {
            IIngredient ingredient = stagedIngredientEntry.getValue();

            if (testIngredient instanceof MCOreDictEntry) {
                if (ingredient instanceof MCOreDictEntry) {
                    if (((MCOreDictEntry) testIngredient).getName().equals(((MCOreDictEntry) ingredient).getName())) {
                        return this;
                    }
                }
            } else if (ingredient instanceof MCOreDictEntry) {
                if (ingredient.contains(testIngredient)) {
                    return this;
                }
            } else if (testIngredient instanceof ILiquidStack) {
                if (ingredient.matches((ILiquidStack) testIngredient)) {
                    return this;
                }
            } else if (testIngredient instanceof IItemStack) {
                if (ingredient.matchesExact((IItemStack) testIngredient)) {
                    return this;
                }
            } else if (ingredient.contains(testIngredient)) {
                return this;
            }
        }

        return null;
    }
}
