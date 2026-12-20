package com.smd.gamestages.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;

public final class StagesSyncedEvent extends PlayerEvent {
    public StagesSyncedEvent(EntityPlayer player) {
        super(player);
    }
}
