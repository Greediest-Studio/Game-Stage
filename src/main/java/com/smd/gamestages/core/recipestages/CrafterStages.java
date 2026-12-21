package com.smd.gamestages.core.recipestages;

import com.smd.gamestages.StageRegistry;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.smd.gamestages.GameStages;

public final class CrafterStages {

    private static final Map<String, String[]> containers = new HashMap<>();
    private static final Map<String, String[]> packages = new HashMap<>();
    private static boolean printContainers;

    private CrafterStages () {
    }

    public static void setPrintContainers(boolean print) {
        printContainers = print;
    }

    public static void setContainerStages(String container, String[] stages) {
        merge(containers, container, stages);
    }

    public static void setPackageStages(String packageName, String[] stages) {
        merge(packages, packageName, stages);
    }

    private static void merge(Map<String, String[]> groups, String key, String[] stages) {
        LinkedHashSet<String> merged = new LinkedHashSet<>(Arrays.asList(groups.getOrDefault(key, new String[0])));
        for (String stage : stages) merged.add(StageRegistry.validate(stage));
        merged.forEach(StageRegistry::register);
        groups.put(key, merged.toArray(new String[0]));
    }

    public static String[] getContainerStages(String container) {
        return containers.getOrDefault(container, new String[0]).clone();
    }

    public static String[] getPackageStages(String packageName) {
        return packages.getOrDefault(packageName, new String[0]).clone();
    }

    static boolean allows (String container, String stage) {

        if (printContainers) {
            GameStages.LOGGER.info("Current crafting container: {}", container);
        }
        if (containsStage(containers.get(container), stage)) {
            return true;
        }
        final String normalized = container.toLowerCase(Locale.ROOT);
        return packages.entrySet().stream().anyMatch(entry -> normalized.startsWith(entry.getKey().toLowerCase(Locale.ROOT))
                && containsStage(entry.getValue(), stage));
    }

    private static boolean containsStage (String[] stages, String stage) {

        if (stages != null) {
            for (final String allowed : stages) {
                if (stage.equalsIgnoreCase(allowed)) {
                    return true;
                }
            }
        }
        return false;
    }
}
