package com.smd.gctstages.core;

import com.smd.gctstages.config.Configuration.FlightConfig;
import com.smd.gctstages.config.Configuration.FlightMode;
import com.smd.gctstages.data.StageData;
import java.util.*;

final class FlightStageRules {
    final boolean active;
    private final FlightMode mode;
    private final Set<Integer> dimensions = new HashSet<>();
    private final Set<String> global = new HashSet<>();
    private final Map<Integer, Set<String>> local = new HashMap<>();

    FlightStageRules(FlightConfig config) {
        mode = config.mode;
        for (int id : config.dimensionIdList) dimensions.add(id);
        for (String stage : config.needGameStages.split(",")) {
            if (!stage.trim().isEmpty()) global.add(StageData.normalize(stage.trim()));
        }
        for (String line : config.list) {
            String entry = line.trim();
            if (entry.isEmpty()) continue;
            int split = entry.lastIndexOf(':');
            String ids = entry.substring(split + 1).trim();
            if (split < 1 || entry.substring(0, split).trim().isEmpty()
                    || !ids.startsWith("[") || !ids.endsWith("]")) {
                throw new IllegalArgumentException("Expected stage:[dimension,...] in flightStages.List, got " + line);
            }
            String stage = StageData.normalize(entry.substring(0, split).trim());
            for (String id : ids.substring(1, ids.length() - 1).split(",", -1)) {
                int dimension = Integer.parseInt(id.trim());
                local.computeIfAbsent(dimension, ignored -> new HashSet<>()).add(stage);
            }
        }
        active = config.enabled && (config.restrictCreativeFlight || config.restrictElytra)
                && (!global.isEmpty() || !local.isEmpty() || mode == FlightMode.ALWAYS_DENY
                || mode == FlightMode.ALLOW_LIST || mode == FlightMode.DENY_LIST && !dimensions.isEmpty());
    }

    boolean allows(int dimension, Set<String> owned) {
        if (!active) return true;
        if (mode == FlightMode.ALWAYS_DENY
                || mode == FlightMode.ALLOW_LIST && !dimensions.contains(dimension)
                || mode == FlightMode.DENY_LIST && dimensions.contains(dimension)) return false;
        Set<String> required = local.get(dimension);
        return (global.isEmpty() || owned.containsAll(global)) && (required == null || owned.containsAll(required));
    }
}
