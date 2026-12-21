package com.smd.gamestages.data;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants.NBT;

public final class StageData {

    private final Set<String> stages = new HashSet<>();
    private final Set<String> view = Collections.unmodifiableSet(stages);
    // An empty saved capability is authoritative after a player loses all stages.
    private boolean initialized;
    private boolean retryMigration;

    public boolean needsMigration() {
        return !initialized;
    }

    public void retryMigrationOnNextLoad() {
        retryMigration = true;
    }

    public static String normalize(String stage) {
        return stage.toLowerCase(Locale.ROOT);
    }

    public Set<String> stages() {
        return view;
    }

    public boolean add(String stage) {
        initialized = true;
        retryMigration = false;
        return stages.add(normalize(stage));
    }

    public boolean remove(String stage) {
        return stages.remove(normalize(stage));
    }

    public int clear() {
        initialized = true;
        retryMigration = false;
        int count = stages.size();
        stages.clear();
        return count;
    }

    void copyFrom(StageData original) {
        stages.clear();
        stages.addAll(original.stages);
        initialized = original.initialized;
        retryMigration = original.retryMigration;
    }

    NBTTagCompound save() {
        NBTTagList list = new NBTTagList();
        for (String stage : stages) {
            list.appendTag(new NBTTagString(stage));
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Stages", list);
        if (retryMigration) tag.setBoolean("RetryMigration", true);
        return tag;
    }

    void load(NBTTagCompound tag) {
        importStages(tag.getTagList("Stages", NBT.TAG_STRING));
        initialized = !tag.getBoolean("RetryMigration") || !stages.isEmpty();
    }

    public void importStages(NBTTagList list) {
        stages.clear();
        for (int i = 0; i < list.tagCount(); i++) {
            add(list.getStringTagAt(i));
        }
        initialized = true;
        retryMigration = false;
    }
}
