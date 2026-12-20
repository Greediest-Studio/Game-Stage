package com.smd.gamestages.proxy;

import java.util.Collections;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;

public class CommonProxy {

    public void preInit() {}

    public void loadComplete() {}

    public EntityPlayer getClientPlayer() {
        return null;
    }

    public void syncClientStages(INetHandler connection, String[] stages) {}

    public Set<String> getClientStages(EntityPlayer player) {
        return Collections.emptySet();
    }
}
