package com.smd.gctstages;

import java.util.Collection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import com.smd.gctstages.event.GameStageEvent;
import net.minecraftforge.common.MinecraftForge;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.smd.gctstages.config.Configuration;
import com.smd.gctstages.data.StageCapability;
import com.smd.gctstages.data.StageData;
import com.smd.gctstages.network.PacketSyncStages;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.util.FakePlayer;

public final class Stages {
    static Consumer<EntityPlayerMP> questRefresh;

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

    private static final Map<StageData, Set<String>> pending = new IdentityHashMap<>();

    private static boolean change(EntityPlayer player, StageData data, String stage, boolean grant) {
        String name = StageData.normalize(stage);
        if (data.stages().contains(name) == grant) return false;
        Set<String> active = pending.computeIfAbsent(data, ignored -> new HashSet<>());
        if (!active.add(name)) return false;
        try {
            GameStageEvent event = grant ? new GameStageEvent.Add(player, name)
                                         : new GameStageEvent.Remove(player, name);
            if (MinecraftForge.EVENT_BUS.post(event)) return false;
            boolean changed = grant ? data.add(name) : data.remove(name);
            if (changed && questRefresh != null && player instanceof EntityPlayerMP) {
                questRefresh.accept((EntityPlayerMP) player);
            }
            return changed;
        } finally {
            active.remove(name);
            if (active.isEmpty()) pending.remove(data);
        }
    }

    public static void add(EntityPlayer player, String stage) {
        StageData data = writable(player);
        if (data != null && change(player, data, stage, true)) sync(player);
    }

    public static void remove(EntityPlayer player, String stage) {
        StageData data = writable(player);
        if (data != null && change(player, data, stage, false)) sync(player);
    }

    public static void update(EntityPlayer player, Collection<String> stages, boolean grant) {
        StageData data = writable(player);
        if (data == null) return;
        changeAll(player, data, stages, grant);
    }

    private static int changeAll(EntityPlayer player, StageData data, Collection<String> stages, boolean grant) {
        int count = 0;
        for (String stage : new ArrayList<>(stages)) {
            if (change(player, data, stage, grant)) count++;
        }
        if (count > 0) sync(player);
        return count;
    }

    public static int clear(EntityPlayer player) {
        StageData data = writable(player);
        if (data == null) return 0;
        int removed = changeAll(player, data, data.stages(), false);
        if (data.stages().isEmpty()) data.clear(); // Mark even an empty save as initialized.
        return removed;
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
