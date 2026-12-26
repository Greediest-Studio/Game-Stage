package com.smd.gctstages.core.miningstages;

import com.google.common.collect.TreeMultimap;
import com.smd.gctstages.StageRegistry;
import com.smd.gctstages.Stages;
import com.smd.gctstages.core.orestages.OreTiersAPI;
import java.util.Set;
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

    public static String[] getHarvestLevelStages(int level) {
        Integer threshold = REQUIRED.keySet().floor(level);
        return threshold == null ? new String[0] : REQUIRED.get(threshold).toArray(new String[0]);
    }

    /** Returns one unlock option for display, or null when mining is allowed. */
    @Nullable
    public static String getMissingStage(@Nullable EntityPlayer player, IBlockState state) {
        if (REQUIRED.isEmpty() || player == null || player.isCreative()) return null;
        return getMissingStageForVisibleState(player, OreTiersAPI.getVisibleState(player, state));
    }

    @Nullable
    public static String getMissingStageForVisibleState(EntityPlayer player, IBlockState state) {
        if (player.isCreative()) return null;
        Integer threshold = REQUIRED.keySet().floor(state.getBlock().getHarvestLevel(state));
        if (threshold == null) return null;

        // A higher mining stage also unlocks every lower threshold.
        Set<String> owned = Stages.get(player);
        for (int level : REQUIRED.keySet().descendingSet()) {
            if (level < threshold) break;
            if (Stages.any(owned, REQUIRED.get(level))) return null;
        }
        return REQUIRED.get(threshold).first();
    }
}
