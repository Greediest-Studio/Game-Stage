package net.darkhax.gamestages.data;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants.NBT;

public class StageData implements IStageData {
    
    public static final String TAG_STAGES = "Stages";
    private final Set<String> unlockedStages = new HashSet<>();
    
    @Override
    public Collection<String> getStages () {
        
        return Collections.unmodifiableCollection(this.unlockedStages);
    }
    
    @Override
    public boolean hasStage (String stage) {
        
        return this.unlockedStages.contains(stage.toLowerCase());
    }
    
    @Override
    public void addStage (String stage) {
        
        this.unlockedStages.add(stage.toLowerCase());
    }
    
    @Override
    public void removeStage (String stage) {
        
        this.unlockedStages.remove(stage.toLowerCase());
    }
    
    @Override
    public void clear () {
        
        this.unlockedStages.clear();
    }
    
    @Override
    public void readFromNBT (NBTTagCompound tag) {
        
        final NBTTagList stages = tag.getTagList(TAG_STAGES, NBT.TAG_STRING);
        
        for (int i = 0; i < stages.tagCount(); i++) {
            
            this.addStage(stages.getStringTagAt(i));
        }
    }
    
    @Override
    public NBTTagCompound writeToNBT () {
        
        final NBTTagCompound tag = new NBTTagCompound();
        final NBTTagList stages = new NBTTagList();

        for (final String stage : this.getStages()) {
            stages.appendTag(new NBTTagString(stage));
        }

        tag.setTag(TAG_STAGES, stages);
        return tag;
    }
}
