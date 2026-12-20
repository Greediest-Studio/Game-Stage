package com.smd.gamestages.integration.crafttweaker.stages;

import crafttweaker.api.item.IIngredient;
import com.smd.gamestages.integration.crafttweaker.stages.type.TypeCustom;

import java.util.*;
import java.util.regex.Pattern;

final class StageScriptSupport {
    /**
     * Get the CustomType from a List of Types which matches the value passed.
     */
    @SuppressWarnings("unchecked")
    public static <T> TypeCustom getCustomTypeByValue(List<TypeCustom> customTypes, T value) {
        for (TypeCustom customType : customTypes) {
            if (customType != null && customType.getStage() != null) {
                if (customType.getValue() instanceof IIngredient[] && Arrays.asList((T[]) customType.getValue()).contains(value)) {
                    return customType;
                } else if (customType.getValue().equals(value)) {
                    return customType;
                }
            }
        }

        return null;
    }

    public static String validateRecipeName(String name) {
        String recipeNameRegex = "([a-z-A-Z0-9][\\w\\-/]*)$";
        Pattern withoutModId = Pattern.compile("^" + recipeNameRegex);
        if (withoutModId.matcher(name).matches()) {
            return String.format("minecraft:%s", name);
        }

        Pattern pattern = Pattern.compile("^([a-z-A-Z]\\w+):" + recipeNameRegex);
        return pattern.matcher(name).matches() ? name : null;
    }

    /**
     * Clean the String name. This is to prevent any possible issues and to keep things clean.
     */
    public static String cleanName(String uncleaned) {
        return uncleaned
                .replaceAll("[^A-Za-z_\\s]", "")
                .replaceAll("\\s+", " ")
                .replaceAll("\\s+", "_")
                .toLowerCase();
    }
}
