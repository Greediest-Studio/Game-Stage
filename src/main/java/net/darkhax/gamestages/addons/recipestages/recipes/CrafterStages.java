package net.darkhax.gamestages.addons.recipestages.recipes;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.darkhax.gamestages.GameStages;

public final class CrafterStages {

    public static final Map<String, String[]> containers = new HashMap<>();
    public static final Map<String, String[]> packages = new HashMap<>();
    public static boolean printContainers;

    private CrafterStages () {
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
