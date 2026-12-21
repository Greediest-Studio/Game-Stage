package com.smd.gamestages.mixin.client;

import com.smd.gamestages.core.orestages.client.OreStagesClient;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockModelShapes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BlockModelShapes.class)
public abstract class BlockModelShapesMixin {
    @ModifyVariable(method = "getModelForState", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private IBlockState gamestages$selectState(IBlockState state) {
        return OreStagesClient.selectState(state);
    }
}
