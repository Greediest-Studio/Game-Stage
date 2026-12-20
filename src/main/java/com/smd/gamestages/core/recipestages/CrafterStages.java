package com.smd.gamestages.core.recipestages;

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
        containers.put(container, stages);
    }

    public static void setPackageStages(String packageName, String[] stages) {
        packages.put(packageName, stages);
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
