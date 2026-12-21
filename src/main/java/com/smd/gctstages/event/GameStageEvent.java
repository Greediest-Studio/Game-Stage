package com.smd.gctstages.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.Cancelable;

public abstract class GameStageEvent extends PlayerEvent {
    private final String stageName;

    private GameStageEvent(EntityPlayer player, String stageName) {
        super(player);
        this.stageName = stageName;
    }

    public String getStageName() {
        return stageName;
    }

    @Cancelable
    public static final class Add extends GameStageEvent {
        public Add(EntityPlayer player, String stage) { super(player, stage); }
    }

    @Cancelable
    public static final class Remove extends GameStageEvent {
        public Remove(EntityPlayer player, String stage) { super(player, stage); }
    }
}
