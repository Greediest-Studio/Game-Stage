package com.smd.gctstages.core.orestages;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class OreTiersAPITest {
    @BeforeAll
    static void init() {
        Bootstrap.register();
    }

    @Test
    void rejectsCyclesWithoutInstallingPartialRules() {
        IBlockState a = Blocks.IRON_ORE.getDefaultState();
        IBlockState b = Blocks.GOLD_ORE.getDefaultState();
        IBlockState c = Blocks.STONE.getDefaultState();
        IBlockState d = Blocks.DIAMOND_ORE.getDefaultState();
        try {
            OreTiersAPI.addReplacement("ore_a", a, b, false);
            OreTiersAPI.addReplacement("ore_b", b, c, false);
            assertThrows(IllegalArgumentException.class, () -> OreTiersAPI.addReplacement("self", a, a, false));
            assertThrows(IllegalArgumentException.class, () -> OreTiersAPI.addReplacement("reverse", b, a, true));
            assertThrows(IllegalArgumentException.class, () -> OreTiersAPI.addReplacements("batch",
                    Arrays.asList(d, c), Collections.singletonList(a), false));
            assertSame(b, OreTiersAPI.getStageInfo(a).getSecond());
            assertSame(c, OreTiersAPI.getStageInfo(b).getSecond());
            assertFalse(OreTiersAPI.NON_DEFAULTING.contains(b));
            assertFalse(OreTiersAPI.hasReplacement(d));
            assertFalse(OreTiersAPI.hasReplacement(c));
        } finally {
            for (IBlockState state : Arrays.asList(a, b, c, d)) {
                OreTiersAPI.removeReplacement(state);
                OreTiersAPI.REPLACEMENT_IDS.remove(state.getBlock().getRegistryName().toString());
                OreTiersAPI.getRelevantStates().remove(state);
            }
        }
    }
}
