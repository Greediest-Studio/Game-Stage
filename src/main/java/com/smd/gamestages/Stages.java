package com.smd.gamestages;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.smd.gamestages.common.config.Configuration;
import com.smd.gamestages.data.StageCapability;
import com.smd.gamestages.data.StageData;
import com.smd.gamestages.network.PacketSyncStages;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.util.FakePlayer;

public final class Stages {

    private static volatile Map<String, Set<String>> fakeStages = Collections.emptyMap();

    private Stages() {}

    public static void applyFakePlayerConfig() {
        Map<String, Set<String>> updated = new HashMap<>();
        Configuration.fakePlayers.forEach((name, stages) -> {
            StageData data = new StageData();
            for (String stage : stages) data.add(stage);
            updated.put(name, data.stages());
        });
        fakeStages = updated;
    }

    public static Set<String> get(EntityPlayer player) {
        if (player == null) return Collections.emptySet();
        if (player instanceof FakePlayer) return fakeStages.getOrDefault(player.getName(), Collections.emptySet());
        if (player.world.isRemote) return GameStages.proxy.getClientStages(player);
        StageData data = player.getCapability(StageCapability.TYPE, null);
        return data == null ? Collections.emptySet() : data.stages();
    }

    public static boolean has(EntityPlayer player, String stage) {
        return get(player).contains(StageData.normalize(stage));
    }

    public static boolean any(EntityPlayer player, Collection<String> stages) {
        return any(get(player), stages);
    }

    public static boolean any(Set<String> owned, Collection<String> stages) {
        for (String stage : stages) {
            if (owned.contains(StageData.normalize(stage))) return true;
        }
        return false;
    }

    public static boolean any(EntityPlayer player, String... stages) {
        Set<String> owned = get(player);
        for (String stage : stages) {
            if (owned.contains(StageData.normalize(stage))) return true;
        }
        return false;
    }

    public static boolean all(EntityPlayer player, String... stages) {
        Set<String> owned = get(player);
        for (String stage : stages) {
            if (!owned.contains(StageData.normalize(stage))) return false;
        }
        return true;
    }

    private static StageData writable(EntityPlayer player) {
        if (player == null || player instanceof FakePlayer || player.world.isRemote) return null;
        return player.getCapability(StageCapability.TYPE, null);
    }

    public static void add(EntityPlayer player, String stage) {
        StageData data = writable(player);
        if (data != null && data.add(stage)) sync(player);
    }

    public static void remove(EntityPlayer player, String stage) {
        StageData data = writable(player);
        if (data != null && data.remove(stage)) sync(player);
    }

    public static void update(EntityPlayer player, Collection<String> stages, boolean grant) {
        StageData data = writable(player);
        if (data == null) return;
        boolean changed = false;
        for (String stage : stages) {
            changed |= grant ? data.add(stage) : data.remove(stage);
        }
        if (changed) sync(player);
    }

    public static int clear(EntityPlayer player) {
        StageData data = writable(player);
        int count = data == null ? 0 : data.clear();
        if (count > 0) sync(player);
        return count;
    }

    public static void sync(EntityPlayer player) {
        if (player instanceof EntityPlayerMP && !(player instanceof FakePlayer)) {
            EntityPlayerMP target = (EntityPlayerMP) player;
            if (target.connection != null) {
                GameStages.NETWORK.sendTo(new PacketSyncStages(get(target)), target);
            }
        }
    }
}
