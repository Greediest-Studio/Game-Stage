package com.smd.gamestages.core.tieredtooltips;

import com.smd.gamestages.StageRegistry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class TooltipColors {

    private static final Map<String, Colors> COLORS = new ConcurrentHashMap<>();

    private TooltipColors() {
    }

    public static void set(String stage, int background, int borderStart, int borderEnd) {
        COLORS.put(StageRegistry.register(stage), new Colors(background, borderStart, borderEnd));
    }

    static Colors get(String stage) {
        return stage == null ? null : COLORS.get(stage);
    }

    static final class Colors {
        final int background;
        final int borderStart;
        final int borderEnd;

        private Colors(int background, int borderStart, int borderEnd) {
            this.background = background;
            this.borderStart = borderStart;
            this.borderEnd = borderEnd;
        }
    }
}
