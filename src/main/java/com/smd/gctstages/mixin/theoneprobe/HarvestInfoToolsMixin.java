package com.smd.gctstages.mixin.theoneprobe;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctstages.core.orestages.OreTiersAPI;
import com.smd.gctstages.util.BlockUtils;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "mcjty.theoneprobe.apiimpl.providers.HarvestInfoTools", remap = false)
public abstract class HarvestInfoToolsMixin {
    @WrapOperation(method = {"showHarvestInfo", "showCanBeHarvested"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/Block;canHarvestBlock(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/player/EntityPlayer;)Z"))
    private static boolean gctstages$canHarvest(Block block, IBlockAccess world, BlockPos pos,
                                               EntityPlayer player, Operation<Boolean> original) {
        IBlockState actual = world.getBlockState(pos);
        IBlockState visible = OreTiersAPI.getVisibleState(player, actual);
        // Forge reads the state at pos again, which would pair the visible block with the hidden ore.
        if (visible != actual && block == visible.getBlock()) {
            return BlockUtils.canHarvestSafely(visible, player);
        }
        return original.call(block, world, pos, player);
    }
}
