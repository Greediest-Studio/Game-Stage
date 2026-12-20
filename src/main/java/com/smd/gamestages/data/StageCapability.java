package com.smd.gamestages.data;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

public final class StageCapability implements ICapabilitySerializable<NBTTagCompound> {

    @CapabilityInject(StageData.class)
    public static final Capability<StageData> TYPE = null;

    private final StageData data = new StageData();

    public static void register() {
        CapabilityManager.INSTANCE.register(StageData.class, new Capability.IStorage<StageData>() {
            @Override
            public NBTBase writeNBT(Capability<StageData> type, StageData data, EnumFacing side) {
                return data.save();
            }

            @Override
            public void readNBT(Capability<StageData> type, StageData data, EnumFacing side, NBTBase tag) {
                data.load((NBTTagCompound) tag);
            }
        }, StageData::new);
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == TYPE;
    }

    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        return capability == TYPE ? TYPE.cast(data) : null;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        return data.save();
    }

    @Override
    public void deserializeNBT(NBTTagCompound tag) {
        data.load(tag);
    }
}
