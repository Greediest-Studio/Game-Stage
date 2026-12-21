package com.smd.gamestages;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;

/** One active stage per key. A later assignment replaces the previous one. */
public final class StageRules<K> {
    private final Map<K, String> rules = new LinkedHashMap<>();

    public StageRules() {
        StageRegistry.track(rules::values);
    }

    public void put(K key, String stage) {
        Objects.requireNonNull(key, "Missing rule target");
        String name = StageRegistry.validate(stage);
        StageRegistry.warnConflict(key, rules.put(key, name), name);
    }

    public String get(K key) {
        return rules.get(key);
    }

    public boolean allows(K key, EntityPlayer player) {
        String required = get(key);
        return required == null || Stages.has(player, required);
    }

    public boolean allows(K key, Set<String> owned) {
        String required = get(key);
        return required == null || owned.contains(required);
    }

    public boolean isEmpty() {
        return rules.isEmpty();
    }
}
