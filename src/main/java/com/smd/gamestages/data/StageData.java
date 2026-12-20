package com.smd.gamestages.data;

import java.util.Collection;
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

    public static String normalize(String stage) {
        return stage.toLowerCase(Locale.ROOT);
    }

    public Set<String> stages() {
        return view;
    }

    public boolean add(String stage) {
        return stages.add(normalize(stage));
    }

    public boolean remove(String stage) {
        return stages.remove(normalize(stage));
    }

    public int clear() {
        int count = stages.size();
        stages.clear();
        return count;
    }

    void replace(Collection<String> normalizedStages) {
        stages.clear();
        stages.addAll(normalizedStages);
    }

    NBTTagCompound save() {
        NBTTagList list = new NBTTagList();
        for (String stage : stages) {
            list.appendTag(new NBTTagString(stage));
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Stages", list);
        return tag;
    }

    void load(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList("Stages", NBT.TAG_STRING);
        stages.clear();
        for (int i = 0; i < list.tagCount(); i++) {
            add(list.getStringTagAt(i));
        }
    }
}
