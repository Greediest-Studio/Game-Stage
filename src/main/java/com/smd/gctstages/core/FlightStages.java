package com.smd.gctstages.core;

import com.smd.gctstages.GameStages;
import com.smd.gctstages.Stages;
import com.smd.gctstages.Tags;
import com.smd.gctstages.config.Configuration;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class FlightStages {
    private static volatile FlightStageRules rules;
    private static final Map<EntityPlayerMP, Long> nextMessage = new WeakHashMap<>();

    public static void reload() {
        try {
            rules = new FlightStageRules(Configuration.flightStages);
        } catch (IllegalArgumentException ex) {
            GameStages.LOGGER.error("Invalid flightStages.List, keeping previous rules", ex);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        FlightStageRules current = rules;
        if (current == null || !current.active || event.phase != TickEvent.Phase.END
                || !(event.player instanceof EntityPlayerMP) || event.player instanceof FakePlayer) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        Configuration.FlightConfig config = Configuration.flightStages;
        boolean flying = config.restrictCreativeFlight && player.capabilities.isFlying;
        boolean gliding = config.restrictElytra && player.isElytraFlying();
        if ((!flying && !gliding) || player.isSpectator() || (config.ignoreCreativePlayers && player.isCreative())
                || current.allows(player.dimension, Stages.get(player))) return;
        if (flying) {
            player.capabilities.isFlying = false;
            player.sendPlayerAbilities();
        }
        if (gliding) player.clearElytraFlying();
        if (!config.sendStatusMessage) return;
        long now = System.nanoTime();
        Long next = nextMessage.get(player);
        if (next != null && now - next < 0) return;
        nextMessage.put(player, now + config.messageCooldown * 1000000000L);
        player.sendStatusMessage(config.fixedStatusMessage.isEmpty()
                ? new TextComponentTranslation("gctstages.flight.denied")
                : new TextComponentString(config.fixedStatusMessage), true);
    }
}
