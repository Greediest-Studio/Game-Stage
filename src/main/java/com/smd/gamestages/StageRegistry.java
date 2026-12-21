package com.smd.gamestages;

import com.smd.gamestages.data.StageData;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.apache.logging.log4j.LogManager;

/** Stage declarations survive individual rule removals and never grant player progress. */
public final class StageRegistry {
    private static final Set<String> names = new LinkedHashSet<>();
    private static final Set<String> view = Collections.unmodifiableSet(names);

    private StageRegistry() {}

    public static String validate(String stage) {
        if (stage == null || stage.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing stage name");
        }
        return StageData.normalize(stage);
    }

    public static String register(String stage) {
        String name = validate(stage);
        names.add(name);
        return name;
    }

    public static Set<String> getStages() {
        return view;
    }

    public static void warnConflict(Object target, String previous, String incoming) {
        if (previous != null && !previous.equalsIgnoreCase(incoming)) {
            LogManager.getLogger("GameStages").warn("Conflicting stages for {}: {} and {}", target, previous, incoming);
        }
    }
}
