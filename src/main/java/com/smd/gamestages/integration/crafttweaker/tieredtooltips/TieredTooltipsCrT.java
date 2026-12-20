package com.smd.gamestages.integration.crafttweaker.tieredtooltips;

import com.smd.gamestages.core.tieredtooltips.TooltipColors;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.tieredtooltips")
public final class TieredTooltipsCrT {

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
                TooltipColors.set(stage, parseColor(background, 0xF0), parseColor(borderStart, 0x50),
                        parseColor(borderEnd, 0x50));
            }

            @Override
            public String describe () {
                return "Setting tooltip colors for stage " + stage;
            }
        });
    }

    private static int parseColor (String color, int defaultAlpha) {
        if (color == null || !color.matches("[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) {
            throw new IllegalArgumentException("Expected a 6-digit RGB or 8-digit ARGB tooltip color: " + color);
        }
        final int value = Integer.parseUnsignedInt(color, 16);
        return color.length() == 6 ? (defaultAlpha << 24) | value : value;
    }
}
