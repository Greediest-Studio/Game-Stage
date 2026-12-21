package com.smd.gamestages;

import com.smd.gamestages.data.StageData;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.LinkedHashSet;
import java.util.Set;
import org.apache.logging.log4j.LogManager;

/** Explicit declarations and live rule references are independent of player progress. */
public final class StageRegistry {
    private static final Set<String> names = new LinkedHashSet<>();
    private static final List<Supplier<Collection<String>>> sources = new ArrayList<>();

    public static void track(Supplier<Collection<String>> source) {
        sources.add(source);
    }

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
        Set<String> snapshot = new LinkedHashSet<>(names);
        for (Supplier<Collection<String>> source : sources) snapshot.addAll(source.get());
        return Collections.unmodifiableSet(snapshot);
    }

    public static void warnConflict(Object target, String previous, String incoming) {
        if (previous != null && !previous.equalsIgnoreCase(incoming)) {
            LogManager.getLogger("GameStages").warn("Conflicting stages for {}: {} and {}", target, previous, incoming);
        }
    }
}
