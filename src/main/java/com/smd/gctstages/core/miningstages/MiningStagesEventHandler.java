package com.smd.gctstages.core.miningstages;

import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class MiningStagesEventHandler {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBreakSpeed(BreakSpeed event) {
        if (MiningStagesAPI.getMissingStage(event.getEntityPlayer(), event.getState()) != null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBreak(BreakEvent event) {
        if (MiningStagesAPI.getMissingStage(event.getPlayer(), event.getState()) != null) {
            event.setCanceled(true);
        }
    }
}
