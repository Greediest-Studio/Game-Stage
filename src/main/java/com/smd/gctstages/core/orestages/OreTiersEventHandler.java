package com.smd.gctstages.core.orestages;

import com.smd.gctstages.util.BlockUtils;
import com.smd.gctstages.GameStages;
import com.smd.gctstages.Stages;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Tuple;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.BlockEvent.HarvestDropsEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class OreTiersEventHandler {

    // Forge can post the same event again while evaluating a replacement. Different
    // event kinds can legitimately query the same state (e.g. speed and harvest).
    private final ThreadLocal<Set<IBlockState>> harvesting = ThreadLocal.withInitial(HashSet::new);
    private final ThreadLocal<Set<IBlockState>> mining = ThreadLocal.withInitial(HashSet::new);
    private final ThreadLocal<Set<IBlockState>> dropping = ThreadLocal.withInitial(HashSet::new);

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        final Tuple<String, IBlockState> stageInfo = OreTiersAPI.getStageInfo(event.getTargetBlock());

        if (stageInfo != null && !Stages.has(event.getEntityPlayer(), stageInfo.getFirst())) {
            Set<IBlockState> active = harvesting.get();
            if (!active.add(event.getTargetBlock())) return;
            try {
                event.setCanHarvest(event.getEntityPlayer().canHarvestBlock(stageInfo.getSecond()));
            } finally {
                active.remove(event.getTargetBlock());
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBlockRightClick(PlayerInteractEvent.RightClickBlock event) {
        final Tuple<String, IBlockState> stageInfo = OreTiersAPI.getStageInfo(event.getWorld().getBlockState(event.getPos()));

        if (stageInfo != null && (event.getEntityPlayer() == null || !Stages.has(event.getEntityPlayer(), stageInfo.getFirst()))) {
            event.setUseBlock(Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockBreak(BreakEvent event) {
        final Tuple<String, IBlockState> stageInfo = OreTiersAPI.getStageInfo(event.getState());

        // Checks if the block has a stage and the player is not valid to break it.
        if (stageInfo != null && (event.getPlayer() == null || !Stages.has(event.getPlayer(), stageInfo.getFirst()))) {
            // Sets the EXP to drop to 0
            event.setExpToDrop(0);

            // Checks if the player can't harvest the original block, but they can harvest the
            // replacement block
            if (!ForgeHooks.canHarvestBlock(event.getState().getBlock(), event.getPlayer(), event.getWorld(), event.getPos()) && BlockUtils.canHarvestSafely(stageInfo.getSecond(), event.getPlayer())) {
                // Drops the replacement block instead
                BlockUtils.dropBlockSafely(event.getWorld(), event.getPlayer(), event.getPos(), stageInfo.getSecond());
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBreakSpeed(BreakSpeed event) {
        try {
            final Tuple<String, IBlockState> stageInfo = OreTiersAPI.getStageInfo(event.getState());

            // Checks if the block has a stage and the player is not valid to break it.
            if (stageInfo != null && (event.getEntityPlayer() == null || !Stages.has(event.getEntityPlayer(), stageInfo.getFirst()))) {
                Set<IBlockState> active = mining.get();
                if (!active.add(event.getState())) return;
                try {
                    event.setNewSpeed(BlockUtils.getBreakSpeedToMatch(event.getState(), stageInfo.getSecond(), event.getEntityPlayer().world, event.getEntityPlayer(), event.getPos()));
                } finally {
                    active.remove(event.getState());
                }
            }
        } catch (final Exception e) {
            GameStages.LOGGER.trace("Error calculating mining speed!", e);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockDrops(HarvestDropsEvent event) {
        final Tuple<String, IBlockState> stageInfo = OreTiersAPI.getStageInfo(event.getState());

        if (stageInfo == null) return;
        if (event.getHarvester() == null ? OreTiersAPI.NON_DEFAULTING.contains(event.getState())
                : Stages.has(event.getHarvester(), stageInfo.getFirst())) return;

        Set<IBlockState> active = dropping.get();
        if (!active.add(event.getState())) return;
        try {
            IBlockState target = stageInfo.getSecond();
            NonNullList<ItemStack> drops = NonNullList.create();
            target.getBlock().getDrops(drops, event.getWorld(), event.getPos(), target, event.getFortuneLevel());
            event.getDrops().clear();
            event.getDrops().addAll(drops);
            event.setDropChance(ForgeEventFactory.fireBlockHarvesting(event.getDrops(), event.getWorld(), event.getPos(),
                    target, event.getFortuneLevel(), event.getDropChance(), event.isSilkTouching(), event.getHarvester()));
        } finally {
            active.remove(event.getState());
        }
    }
}
