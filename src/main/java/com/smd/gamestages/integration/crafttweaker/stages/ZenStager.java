package com.smd.gamestages.integration.crafttweaker.stages;

import com.smd.gamestages.integration.crafttweaker.recipestages.Recipes;
import com.google.common.collect.Lists;
import com.smd.gamestages.integration.crafttweaker.stages.type.*;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.liquid.ILiquidStack;
import net.minecraft.util.ResourceLocation;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@ZenRegister
@ZenClass("mods.zenstages.ZenStager")
public class ZenStager {
    private static Map<String, Stage> stageMap = new HashMap<>();
    private static List<TypeCustom> customTypes = new ArrayList<>();

    /*
        List used to Store Overrides set when making an Override Type. This List is used on the Builder for the Mod Type
        to prevent staging of that IIngredient.
    */
    public static List<IIngredient> stagingOverrides = new ArrayList<>();

    public static Map<String, Map<ResourceLocation, List<IItemStack>>> modItemOverrides = new HashMap<>();

    @ZenMethod
    public static Stage initStage(String name) {
        if (name == null || name.isEmpty()) {
            CraftTweakerAPI.logError(String.format("[ZenStager] Name %s cannot be null or less than one!", name));

            return null;
        }
        String safeName = StageScriptSupport.cleanName(name);

        if (stageMap.containsKey(safeName)) {
            CraftTweakerAPI.logError(String.format("[ZenStager] Failed to create stage %s due to name already existing.", safeName));

            return null;
        }
        Stage stage = new Stage(safeName);
        stageMap.put(safeName, stage);

        return stage;
    }

    /**
     * Custom Types are used when the designer wants to use Custom Types for things such as events using
     * CraftTweaker/ZenEvents to name one example.
     * <p>
     * This is a new idea and would be built upon after time as needs change for the idea.
     */
    @ZenMethod
    public static TypeCustom initCustomType(String name, String value) {
        return createCustomType(name, value);
    }

    @ZenMethod
    public static TypeCustom initCustomType(String name, String[] value) {
        return createCustomType(name, value);
    }

    @ZenMethod
    public static TypeCustom initCustomType(String name, int value) {
        return createCustomType(name, value);
    }

    @ZenMethod
    public static TypeCustom initCustomType(String name, int[] value) {
        return createCustomType(name, value);
    }

    @ZenMethod
    public static TypeCustom initCustomType(String name, IIngredient value) {
        return createCustomType(name, value);
    }

    @ZenMethod
    public static TypeCustom initCustomType(String name, IIngredient[] value) {
        return createCustomType(name, value);
    }

    @ZenMethod
    public static void addPackage(String packageName, Stage[] stages) {
        for (Stage stage : stages) {
            stage.addPackage(packageName);
        }
    }

    @ZenMethod
    public static void addContainer(String containerName, Stage[] stages) {
        for (Stage stage : stages) {
            stage.addContainer(containerName);
        }
    }

    @ZenMethod
    public static void addModItemOverrides(String modId, IIngredient... overrides) {
        if (getStageForType(TypeMod.class, modId) == null) {
            CraftTweakerAPI.logError(String.format("Failed to add item overrides for `%s` as the mod ID has not been staged", modId));
            return;
        }

        if (!modItemOverrides.containsKey(modId)) {
            modItemOverrides.put(modId, new HashMap<>());
        }

        Map<ResourceLocation, List<IItemStack>> modSpecificItemOverrides = modItemOverrides.get(modId);

        for (IIngredient override : overrides) {
            for (IItemStack item : override.getItems()) {
                ResourceLocation resourceLocation = new ResourceLocation(item.getDefinition().getId());
                if (modSpecificItemOverrides.containsKey(resourceLocation))
                    modSpecificItemOverrides.get(resourceLocation).add(item);
                else
                    modSpecificItemOverrides.put(resourceLocation, Lists.newArrayList(item));
            }
        }
    }

    @ZenMethod
    public TypeCustom getCustomType(String name) {
        for (TypeCustom customType : customTypes) {
            if (customType.getName().endsWith(name)) {
                return customType;
            }
        }

        return null;
    }

    @ZenMethod
    public static Map<String, Stage> getStageMap() {
        return stageMap;
    }

    public static List<String> getDeclaredStageNames() {
        return stageMap.values().stream().map(Stage::getStage).collect(Collectors.toList());
    }

    @ZenMethod
    public static Stage getStage(String stage) {
        return stageMap.get(stage.toLowerCase());
    }

    @ZenMethod
    public static Stage getIngredientStage(IIngredient ingredient) {
        if (ingredient == null) {
            return null;
        }

        for (Stage stage : stageMap.values()) {
            if (stage.isIngredientStaged(ingredient)) {
                return stage;
            }
        }

        return null;
    }

    @ZenMethod
    public static Stage getLiquidStage(ILiquidStack liquidStack) {
        return getIngredientStage(liquidStack);
    }

    @ZenMethod
    public static Map<Stage, ILiquidStack[]> getStagedLiquids() {
        Map<Stage, ILiquidStack[]> liquidStacks = new HashMap<>();
        for (Stage stage : stageMap.values()) {
            List<ILiquidStack> liquidStackList = stage.getStagedLiquids();
            if (liquidStackList.size() < 1) {
                continue;
            }
            ILiquidStack[] fluidStacks = new ILiquidStack[]{};
            fluidStacks = liquidStackList.toArray(fluidStacks);

            liquidStacks.put(stage, fluidStacks);
        }

        return liquidStacks;
    }

    @ZenMethod
    public static Stage getRecipeNameStage(String recipeName) {
        for (Stage stage : stageMap.values()) {
            if (stage.getRecipeNameStage(recipeName) != null) {
                return stage;
            }
        }

        return null;
    }

    @ZenMethod
    public static Stage getDimensionStage(int dimension) {
        for (Stage stage : stageMap.values()) {
            if (stage.getDimensionStage(dimension) != null) {
                return stage;
            }
        }

        return null;
    }

    @ZenMethod
    public static List<Stage> getContainerStages(String container) {
        return getStagesForGroup(container, Stage::containers);
    }

    @ZenMethod
    public static List<Stage> getPackageStages(String packageName) {
        return getStagesForGroup(packageName, Stage::packages);
    }

    private static List<Stage> getStagesForGroup(String name, Function<Stage, List<String>> groups) {
        List<Stage> result = new ArrayList<>();
        for (Stage stage : stageMap.values()) {
            for (String group : groups.apply(stage)) {
                if (Objects.equals(group, name)) {
                    result.add(stageMap.get(stage.getStage()));
                }
            }
        }
        return result.isEmpty() ? null : result;
    }

    @ZenMethod
    public static Stage getMobStage(String mobName) {
        for (Stage stage : stageMap.values()) {
            if (stage.getMobStage(mobName) != null) {
                return stage;
            }
        }

        return null;
    }

    @ZenMethod
    public static Stage getModStage(String modId) {
        for (Stage stage : stageMap.values()) {
            if (stage.getModStage(modId) != null) {
                return stage;
            }
        }

        return null;
    }

    @ZenMethod
    public static Stage getTiCMaterialStage(String material) {
        for (Stage stage : stageMap.values()) {
            if (stage.getTiCMaterialStage(material) != null) {
                return stage;
            }
        }

        return null;
    }

    @ZenMethod
    public static Stage getTiCToolStage(String toolName) {
        for (Stage stage : stageMap.values()) {
            if (stage.getTiCToolStage(toolName) != null) {
                return stage;
            }
        }

        return null;
    }

    @ZenMethod
    public static Stage getCustomStage(String slug, String value) {
        return getCustomTypeStage(slug, value);
    }

    @ZenMethod
    public static Stage getCustomStage(String slug, int value) {
        return getCustomTypeStage(slug, value);
    }

    @ZenMethod
    public static Stage getCustomStage(String slug, IIngredient value) {
        return getCustomTypeStage(slug, value);
    }

    @ZenMethod
    public static boolean isStaged(String slug, String value) {
        switch (slug.toLowerCase()) {
            case "container":
                return stageMap.values().stream().anyMatch(stage -> stage.containers().contains(value));
            case "mod":
                return getStageForType(TypeMod.class, value) != null;
            case "package":
                return stageMap.values().stream().anyMatch(stage -> stage.packages().contains(value));
            case "recipename":
                return getStageForType(TypeRecipeName.class, value) != null;
            case "tinker":
                return getStageForType(TypeTinker.class, value) != null;
            case "mob":
                return getMobStage(value) != null;
        }

        return hasCustomType(slug, value);
    }

    @ZenMethod
    public static boolean isStaged(String slug, int value) {
        switch (slug.toLowerCase()) {
            case "dimension":
                return getDimensionStage(value) != null;
        }

        return hasCustomType(slug, value);
    }

    @ZenMethod
    public static boolean isStaged(String slug, IIngredient value) {
        switch (slug.toLowerCase()) {
            case "ingredient":
                return getStageForType(TypeIngredient.class, value) != null;
            case "ore":
                return stageMap.values().stream().anyMatch(stage ->
                        stage.registrationValues(Stage.RuleKind.ORE_INGREDIENT).anyMatch(ore -> Objects.equals(ore, value)));
        }

        return hasCustomType(slug, value);
    }

    @ZenMethod
    public static void checkConflicts() {
        CraftTweakerAPI.logInfo("[Stage Duplicate] Starting duplicate checks....");

        DupeChecker.logConflicts(stageMap.values());

        CraftTweakerAPI.logInfo("[Stage Duplicate] Completed duplicate checks!");
    }

    @ZenMethod
    public static void buildAll() {
        stageMap.values().forEach(Stage::validateDependencies);

        CraftTweakerAPI.logInfo(String.format("[ZenStager] Starting build for %s stages...", stageMap.size()));

        Map<String, List<String>> stagedContainers = new HashMap<>();
        Map<String, List<String>> stagedPackages = new HashMap<>();

        // Handle the staging of the Types.
        stageMap.forEach((s, stage) -> {
            collectGroups(stagedContainers, stage.containers(), stage.getStage());
            collectGroups(stagedPackages, stage.packages(), stage.getStage());

            stage.build();
        });

        // Setting of the Recipe Regex's needs to happen after the fact of items being staged etc...
        CraftTweakerAPI.logInfo("[ZenStager] Starting building the recipe stage setting...");
        stageMap.forEach((s, stage) -> stage.buildRecipe());
        CraftTweakerAPI.logInfo("[ZenStager] Completed building the recipe stage setting!");

        // Stage the Containers based on the built stage mapping.
        stagedContainers.forEach((container, stages) -> Recipes.setContainerStage(container, stages.toArray(new String[0])));

        // Stage the Packages based on the built stage mapping.
        stagedPackages.forEach((packageName, stages) -> Recipes.setPackageStage(packageName, stages.toArray(new String[0])));

        CraftTweakerAPI.logInfo(String.format("[ZenStager] Completed build for %s stages!", stageMap.size()));
    }

    /**
     * Create a Custom Type based on the Args provided.
     */
    private static <T> TypeCustom createCustomType(String name, T value) {
        String safeName = StageScriptSupport.cleanName(name);
        CraftTweakerAPI.logInfo(String.format("[ZenStager] Custom Type has been created with the name `%s` use this when accessing a type via the scripts!", safeName));
        TypeCustom<T> customType = new TypeCustom<>(safeName, value);
        customTypes.add(customType);

        return customType;
    }

    /**
     * Get the Stage in which a Custom Type was Staged too.
     */
    @SuppressWarnings("unchecked")
    private static <T> Stage getCustomTypeStage(String slug, T value) {
        List<TypeCustom> customTypes = filterCustomByName(slug);
        for (TypeCustom customType : customTypes) {
            if (customType != null && customType.getStage() != null) {
                if (customType.getValue() instanceof IIngredient[] && Arrays.asList((T[]) customType.getValue()).contains(value)) {
                    return customType.getStage();
                } else if (customType.getValue().equals(value)) {
                    return customType.getStage();
                }
            }
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T> boolean hasCustomType(String slug, T value) {
        List<TypeCustom> customTypes = filterCustomByName(slug);
        for (TypeCustom customType : customTypes) {
            if (customType.getValue() instanceof IIngredient[] && Arrays.asList((T[]) customType.getValue()).contains(value)) {
                return true;
            } else if (customType.getValue().equals(value)) {
                return true;
            }
        }

        return false;
    }

    static List<TypeCustom> filterCustomByStage(Stage stage, String slug) {
        return customTypes.stream()
                .filter(t -> t.getStage() == stage && t.getName().equalsIgnoreCase(slug))
                .collect(Collectors.toList());
    }

    private static List<TypeCustom> filterCustomByName(String name) {
        return customTypes.stream().filter(t -> t.getName().equalsIgnoreCase(name)).collect(Collectors.toList());
    }

    private static void collectGroups(Map<String, List<String>> stagedGroups, List<String> groups, String stage) {
        for (String group : groups) {
            stagedGroups.computeIfAbsent(group, key -> new ArrayList<>()).add(stage);
        }
    }

    /**
     * Return the Stage in which the value is set in. Otherwise returns Null.
     */
    private static <T extends TypeBase, J> Stage getStageForType(Class<T> clazz, J value) {
        for (Stage stage : stageMap.values()) {
            if (stage.getStage(clazz, value) != null) {
                return stage;
            }
        }

        return null;
    }
}
