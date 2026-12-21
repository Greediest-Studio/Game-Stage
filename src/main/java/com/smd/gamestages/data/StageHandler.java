package com.smd.gamestages.data;

import com.smd.gamestages.Tags;
import com.smd.gamestages.Stages;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

@EventBusSubscriber(modid = Tags.MOD_ID)
public final class StageHandler {

    private static final ResourceLocation KEY = new ResourceLocation(Tags.MOD_ID, "stage_data");

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = event.getObject();
        if (entity instanceof EntityPlayer && !(entity instanceof FakePlayer) && !entity.world.isRemote) {
            event.addCapability(KEY, new StageCapability());
        }
    }

    @SubscribeEvent
    public static void clonePlayer(Clone event) {
        EntityPlayer player = event.getEntityPlayer();
        if (!player.world.isRemote && !(player instanceof FakePlayer)) {
            StageData original = event.getOriginal().getCapability(StageCapability.TYPE, null);
            if (original != null) player.getCapability(StageCapability.TYPE, null).copyFrom(original);
        }
    }

    @SubscribeEvent
    public static void login(PlayerLoggedInEvent event) {
        Stages.sync(event.player);
    }

    @SubscribeEvent
    public static void respawn(PlayerRespawnEvent event) {
        Stages.sync(event.player);
    }

    @SubscribeEvent
    public static void dimensionChanged(PlayerChangedDimensionEvent event) {
        Stages.sync(event.player);
    }
}
