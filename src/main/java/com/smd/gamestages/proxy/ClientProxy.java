package com.smd.gamestages.proxy;

import java.util.Collections;
import java.util.Set;

import com.google.common.collect.ImmutableSet;
import com.smd.gamestages.core.itemstages.client.LockedItemModels;
import com.smd.gamestages.core.orestages.client.OreStagesClient;
import com.smd.gamestages.core.tieredtooltips.TieredTooltipsClient;
import com.smd.gamestages.event.StagesSyncedEvent;
import com.smd.gamestages.integration.ctm.CTMCompat;
import com.smd.gamestages.integration.jei.itemstages.PluginItemStages;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    // Chunk rendering can read the previous snapshot while the main thread publishes a new one.
    private volatile Set<String> stages = Collections.emptySet();

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
        LockedItemModels.register(Loader.isModLoaded("ctm") ? CTMCompat::isCTM : null);
    }

    @Override
    public void loadComplete() {
        OreStagesClient.register();
        MinecraftForge.EVENT_BUS.register(new TieredTooltipsClient());
        if (Loader.isModLoaded("jei")) {
            PluginItemStages.registerClientHooks();
        }
    }

    @Override
    public EntityPlayer getClientPlayer() {
        return Minecraft.getMinecraft().player;
    }

    @Override
    public void syncClientStages(INetHandler connection, String[] snapshot) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.player == null || mc.player.connection != connection
                    || !mc.player.connection.getNetworkManager().isChannelOpen()) return;
            stages = ImmutableSet.copyOf(snapshot);
            MinecraftForge.EVENT_BUS.post(new StagesSyncedEvent(mc.player));
        });
    }

    @SubscribeEvent
    public void disconnect(ClientDisconnectionFromServerEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.player == null || mc.player.connection.getNetworkManager() == event.getManager()) {
                stages = Collections.emptySet();
            }
        });
    }

    @Override
    public Set<String> getClientStages(EntityPlayer player) {
        return player == getClientPlayer() ? stages : Collections.emptySet();
    }
}
