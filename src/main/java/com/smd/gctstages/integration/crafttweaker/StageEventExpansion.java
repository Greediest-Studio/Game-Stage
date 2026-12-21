package com.smd.gctstages.integration.crafttweaker;

import com.smd.gctstages.event.GameStageEvent;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.event.IEventHandle;
import crafttweaker.api.event.IEventManager;
import crafttweaker.util.EventList;
import crafttweaker.util.IEventHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import stanhebben.zenscript.annotations.ZenExpansion;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenExpansion("crafttweaker.events.IEventManager")
public final class StageEventExpansion {
    private static final EventList<GameStageAddEvent> ADD = new EventList<>();

    @ZenMethod
    public static IEventHandle onGameStageAdd(IEventManager events, IEventHandler<GameStageAddEvent> handler) {
        return ADD.add(handler);
    }

    @SubscribeEvent
    public static void onAdd(GameStageEvent.Add event) {
        if (ADD.hasHandlers()) ADD.publish(new GameStageAddEvent(event));
    }

    private static final EventList<GameStageRemoveEvent> REMOVE = new EventList<>();

    @ZenMethod
    public static IEventHandle onGameStageRemove(IEventManager events, IEventHandler<GameStageRemoveEvent> handler) {
        return REMOVE.add(handler);
    }

    @SubscribeEvent
    public static void onRemove(GameStageEvent.Remove event) {
        if (REMOVE.hasHandlers()) REMOVE.publish(new GameStageRemoveEvent(event));
    }
}
