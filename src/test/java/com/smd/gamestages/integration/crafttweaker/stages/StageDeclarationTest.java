package com.smd.gamestages.integration.crafttweaker.stages;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StageDeclarationTest {

    @Test
    void declarationsAreQueryableBeforeApplyingRules() {
        Map<String, Stage> declarations = ZenStager.getStageMap();
        Map<String, Stage> saved = new HashMap<>(declarations);
        declarations.clear();
        try {
            Stage early = ZenStager.initStage("Early Tools").addDimension(7).addMob("minecraft:zombie", 7);
            Stage late = ZenStager.initStage("Late Tools").addMob("minecraft:blaze");
            ZenStager.addContainer("workbench", new Stage[] {early, late});
            ZenStager.addPackage("example.machines", new Stage[] {late});

            assertSame(early, ZenStager.getDimensionStage(7));
            assertSame(early, ZenStager.getMobStage("minecraft:zombie"));
            assertSame(late, ZenStager.getMobStage("minecraft:blaze"));
            assertTrue(ZenStager.isStaged("dimension", 7));
            assertTrue(ZenStager.isStaged("mob", "minecraft:zombie"));
            assertFalse(ZenStager.isStaged("dimension", 8));
            assertEquals(new HashSet<>(Arrays.asList(early, late)), new HashSet<>(ZenStager.getContainerStages("workbench")));
            assertEquals(Arrays.asList(late), ZenStager.getPackageStages("example.machines"));
            assertNull(ZenStager.getContainerStages("unknown"));

            List<String> batch = ZenStager.getDeclaredStageNames();
            ZenStager.initStage("Optional Tools");
            assertEquals(new HashSet<>(Arrays.asList("early_tools", "late_tools")), new HashSet<>(batch));
        } finally {
            declarations.clear();
            declarations.putAll(saved);
        }
    }
}
