package com.smd.gctstages.mixin.theoneprobe;

import com.smd.gctstages.core.orestages.OreTiersAPI;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "mcjty.theoneprobe.apiimpl.providers.DefaultProbeInfoProvider", remap = false)
public abstract class DefaultProbeInfoProviderMixin {
    // TOP derives the harvest block before calling its standard display overrides.
    @ModifyVariable(method = "addProbeInfo", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private IBlockState gctstages$visibleState(IBlockState state, ProbeMode mode, IProbeInfo info, EntityPlayer player) {
        return OreTiersAPI.getVisibleState(player, state);
    }
}
