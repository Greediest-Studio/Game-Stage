package com.smd.gamestages.core.orestages.client;

import java.util.IdentityHashMap;
import java.util.ListIterator;
import java.util.Map;

import com.smd.gamestages.core.orestages.OreTiersAPI;
import com.smd.gamestages.event.StagesSyncedEvent;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class OreStagesClient {

    private static boolean rendererReloadPending;

    public static void register () {

        MinecraftForge.EVENT_BUS.register(OreStagesClient.class);
        ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(resources -> {
            final Minecraft minecraft = Minecraft.getMinecraft();
            final Map<IBlockState, IBakedModel> models = new IdentityHashMap<>();
            OreTiersAPI.STATE_MAP.forEach((state, rule) -> models.put(state, new BakedModelTiered(rule.getFirst(), state, rule.getSecond())));
            minecraft.getBlockRendererDispatcher().getBlockModelShapes().bakedModelStore.putAll(models);
        });
    }

    @SubscribeEvent
    public static void onStageSync(StagesSyncedEvent event) {
        // Reload chunk renderers for the player
        rendererReloadPending |= !OreTiersAPI.STATE_MAP.isEmpty();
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
