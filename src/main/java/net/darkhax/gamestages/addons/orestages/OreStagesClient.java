package net.darkhax.gamestages.addons.orestages;

import java.util.IdentityHashMap;
import java.util.Map;

import net.darkhax.gamestages.addons.orestages.api.OreTiersAPI;
import net.darkhax.gamestages.addons.orestages.client.renderer.block.model.BakedModelTiered;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.resources.IReloadableResourceManager;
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

    static void queueRendererReload () {

        rendererReloadPending |= !OreTiersAPI.STATE_MAP.isEmpty();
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
