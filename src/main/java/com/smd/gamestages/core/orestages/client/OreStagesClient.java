package com.smd.gamestages.core.orestages.client;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.ListIterator;
import java.util.Map;

import com.smd.gamestages.core.orestages.OreTiersAPI;
import com.smd.gamestages.event.StagesSyncedEvent;
import com.smd.gamestages.Stages;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class OreStagesClient {

    private static boolean rendererReloadPending;
    private static volatile Map<IBlockState, IBlockState> replacements = Collections.emptyMap();

    public static void register () {

        MinecraftForge.EVENT_BUS.register(OreStagesClient.class);
        rebuild(Stages.get(Minecraft.getMinecraft().player));
    }

    public static IBlockState selectState(IBlockState state) {
        return replacements.getOrDefault(state, state);
    }

    private static boolean rebuild(Set<String> stages) {
        Map<IBlockState, IBlockState> next = new IdentityHashMap<>();
        OreTiersAPI.STATE_MAP.forEach((state, rule) -> {
            if (!stages.contains(rule.getFirst())) next.put(state, rule.getSecond());
        });
        if (next.equals(replacements)) return false;
        // Chunk workers may still be reading the previous snapshot.
        replacements = Collections.unmodifiableMap(next);
        return true;
    }

    @SubscribeEvent
    public static void onDisconnect(ClientDisconnectionFromServerEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.player == null || mc.player.connection.getNetworkManager() == event.getManager()) {
                rebuild(Collections.emptySet());
                rendererReloadPending = false;
            }
        });
    }

    @SubscribeEvent
    public static void onStageSync(StagesSyncedEvent event) {
        rendererReloadPending |= rebuild(Stages.get(event.getEntityPlayer()));
    }

    @SubscribeEvent
    public static void onOverlayRendered(RenderGameOverlayEvent.Text event) {
        final Minecraft mc = Minecraft.getMinecraft();
        // Checks if the F3 menu is open
        if (mc.gameSettings.showDebugInfo && event.getRight() != null) {
            // Iterates through the debug menu
            for (final ListIterator<String> iterator = event.getRight().listIterator(); iterator.hasNext();) {
                final String line = iterator.next();

                if (line != null) {
                    for (final String string : OreTiersAPI.REPLACEMENT_IDS.keySet()) {
                        // Checks if the ID is a hidden ID
                        if (line.equalsIgnoreCase(string)) {
                            // Replaces the block id with the hidden ID
                            iterator.set(OreTiersAPI.REPLACEMENT_IDS.get(line));
                            break;
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderTick (TickEvent.RenderTickEvent event) {

        if (event.phase == TickEvent.Phase.START && rendererReloadPending) {
            rendererReloadPending = false;
            final Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft.world != null) {
                minecraft.renderGlobal.loadRenderers();
            }
        }
    }
}
