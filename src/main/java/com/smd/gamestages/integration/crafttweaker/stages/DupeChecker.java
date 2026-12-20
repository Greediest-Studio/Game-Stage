package com.smd.gamestages.integration.crafttweaker.stages;

import com.smd.gamestages.integration.crafttweaker.stages.type.TypeBase;
import com.smd.gamestages.integration.crafttweaker.stages.type.TypeIngredient;
import com.smd.gamestages.integration.crafttweaker.stages.type.TypeMod;
import com.smd.gamestages.integration.crafttweaker.stages.type.TypeRecipeName;
import com.smd.gamestages.integration.crafttweaker.stages.type.TypeTinker;
import crafttweaker.CraftTweakerAPI;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

final class DupeChecker {

    private DupeChecker() {
    }

    static void logConflicts(Collection<Stage> stages) {
        logConflicts(stages, "TypeDimension", stage -> stage.registrationValues(Stage.RuleKind.DIMENSION));
        logConflicts(stages, "TypeMob", stage -> stage.registrationValues(Stage.RuleKind.MOB));
        logConflicts(stages, "TypeOre", stage -> stage.registrationValues(Stage.RuleKind.ORE_INGREDIENT));
        logConflicts(stages, TypeIngredient.class);
        logConflicts(stages, TypeMod.class);
        logConflicts(stages, TypeRecipeName.class);
        logConflicts(stages, TypeTinker.class);
    }

    private static <T extends TypeBase<?>> void logConflicts(Collection<Stage> stages, Class<T> type) {
        logConflicts(stages, type.getSimpleName(),
                stage -> stage.filterEntries(type).stream().map(TypeBase::getValue));
    }

    private static void logConflicts(Collection<Stage> stages, String type, Function<Stage, Stream<?>> values) {
        Map<Object, Set<String>> stagesByValue = new HashMap<>();
        for (Stage stage : stages) {
            values.apply(stage).forEach(value ->
                    stagesByValue.computeIfAbsent(value, key -> new LinkedHashSet<>()).add(stage.getStage()));
        }
        stagesByValue.forEach((value, names) -> {
            if (names.size() > 1) {
                CraftTweakerAPI.logError(String.format(
                        "[Stage Duplicate] Found a duplicate %s stage for `%s` for stages %s", type, value, names));
            }
        });
    }
}
