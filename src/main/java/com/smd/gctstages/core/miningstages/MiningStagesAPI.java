package com.smd.gctstages.core.miningstages;

import com.google.common.collect.TreeMultimap;
import com.smd.gctstages.StageRegistry;
import com.smd.gctstages.Stages;
import java.util.Collections;
import java.util.SortedSet;
import javax.annotation.Nullable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;

public final class MiningStagesAPI {
    private static final TreeMultimap<Integer, String> REQUIRED = TreeMultimap.create();

    private MiningStagesAPI() {}

    public static void addHarvestLevelStage(String stage, int level) {
        if (level < 0) throw new IllegalArgumentException("Harvest level must be non-negative");
        REQUIRED.put(level, StageRegistry.register(stage));
    }

    private static SortedSet<String> requiredStages(int level) {
        Integer threshold = REQUIRED.keySet().floor(level);
        return threshold == null ? Collections.emptySortedSet() : REQUIRED.get(threshold);
    }

    public static String[] getHarvestLevelStages(int level) {
        return requiredStages(level).toArray(new String[0]);
    }

    /** Returns one unlock option for display, or null when mining is allowed. */
    @Nullable
    public static String getMissingStage(@Nullable EntityPlayer player, IBlockState state) {
        if (REQUIRED.isEmpty() || player == null || player.isCreative()) return null;
        SortedSet<String> stages = requiredStages(state.getBlock().getHarvestLevel(state));
        return stages.isEmpty() || Stages.any(player, stages) ? null : stages.first();
    }
}
