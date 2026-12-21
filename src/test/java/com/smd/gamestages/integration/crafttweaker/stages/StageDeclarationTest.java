package com.smd.gamestages.integration.crafttweaker.stages;

import com.smd.gamestages.StageRegistry;
import com.smd.gamestages.core.dimstages.DimensionStages;
import com.smd.gamestages.core.mobstages.MobStages;
import com.smd.gamestages.core.recipestages.CrafterStages;
import com.smd.gamestages.integration.crafttweaker.GameStagesCrT;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StageDeclarationTest {
    @Test
    void rulesDeclareStagesAndRespectDimensionOverrides() {
        DimensionStages.addDimensionStage("Early Tools", 7);
        MobStages.getOrCreateStageInfo("Early Tools", "minecraft:zombie");
        MobStages.getOrCreateStageInfo("Late Tools", "minecraft:zombie", 7);
        assertEquals("early tools", DimensionStages.getStage(7));
        assertEquals("late tools", MobStages.getStage("minecraft:zombie", 7));
        assertEquals("early tools", MobStages.getStage("minecraft:zombie", 8));
        assertTrue(GameStagesCrT.isDeclared("LATE TOOLS"));
        MobStages.getOrCreateStageInfo("Ignored", "minecraft:zombie", 7);
        assertFalse(GameStagesCrT.isDeclared("Ignored"));
        assertEquals("late tools", MobStages.getStage("minecraft:zombie", 7));
        assertThrows(IllegalArgumentException.class, () -> DimensionStages.addDimensionStage(" ", 7));
        assertEquals("early tools", DimensionStages.getStage(7));
    }

    @Test
    void groupsMergeAndDoNotExposeMutableRules() {
        CrafterStages.setContainerStages("bench", new String[]{"A"});
        CrafterStages.setContainerStages("bench", new String[]{"a", "B"});
        CrafterStages.getContainerStages("bench")[0] = "changed";
        assertArrayEquals(new String[]{"a", "b"}, CrafterStages.getContainerStages("bench"));
        assertThrows(UnsupportedOperationException.class, () -> StageRegistry.getStages().clear());
    }

    @Test
    void standaloneAndCustomDeclarations() {
        String[] before = GameStagesCrT.getStages();
        GameStagesCrT.declare("Chapter");
        assertFalse(java.util.Arrays.asList(before).contains("chapter"));
        assertTrue(GameStagesCrT.isDeclared("chapter"));
        GameStagesCrT.addCustom("machine", "1", "Tools");
        GameStagesCrT.addCustom("machine", 1, "Power");
        assertEquals("tools", GameStagesCrT.getCustomStage("machine", "1"));
        assertEquals("power", GameStagesCrT.getCustomStage("machine", 1));
        assertNull(GameStagesCrT.getCustomStage("unknown", 1));
    }
}
