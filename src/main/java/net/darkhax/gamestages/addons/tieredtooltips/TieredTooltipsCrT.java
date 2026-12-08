package net.darkhax.gamestages.addons.tieredtooltips;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.tieredtooltips")
public final class TieredTooltipsCrT {

    private static final Map<String, Colors> COLORS = new ConcurrentHashMap<>();

    private TieredTooltipsCrT () {
    }

    @ZenMethod
    public static void colorStage (String stage, String background, String borderStart, String borderEnd) {
        CraftTweakerAPI.apply(new IAction() {
            @Override
            public void apply () {
                if (stage == null || stage.trim().isEmpty()) {
                    throw new IllegalArgumentException("Empty tooltip stage name");
                }
                COLORS.put(stage, new Colors(parseColor(background, 0xF0), parseColor(borderStart, 0x50), parseColor(borderEnd, 0x50)));
            }

            @Override
            public String describe () {
                return "Setting tooltip colors for stage " + stage;
            }
        });
    }

    static Colors getColors (String stage) {
        return stage == null ? null : COLORS.get(stage);
    }

    private static int parseColor (String color, int defaultAlpha) {
        if (color == null || !color.matches("[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) {
            throw new IllegalArgumentException("Expected a 6-digit RGB or 8-digit ARGB tooltip color: " + color);
        }
        final int value = Integer.parseUnsignedInt(color, 16);
        return color.length() == 6 ? (defaultAlpha << 24) | value : value;
    }

    static final class Colors {
        final int background;
        final int borderStart;
        final int borderEnd;

        private Colors (int background, int borderStart, int borderEnd) {
            this.background = background;
            this.borderStart = borderStart;
            this.borderEnd = borderEnd;
        }
    }
}
