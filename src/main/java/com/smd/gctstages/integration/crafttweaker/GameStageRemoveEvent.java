package com.smd.gctstages.integration.crafttweaker;

import com.smd.gctstages.event.GameStageEvent;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.player.IPlayer;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.gamestages.GameStageRemoveEvent")
public final class GameStageRemoveEvent {
    private final GameStageEvent.Remove event;

    GameStageRemoveEvent(GameStageEvent.Remove event) {
        this.event = event;
    }

    @ZenGetter("player")
    public IPlayer getPlayer() { return CraftTweakerMC.getIPlayer(event.getEntityPlayer()); }

    @ZenGetter("gameStage")
    public String getGameStage() { return event.getStageName(); }

    @ZenGetter("canceled")
    public boolean isCanceled() { return event.isCanceled(); }

    @ZenMethod
    public void cancel() { event.setCanceled(true); }
}
