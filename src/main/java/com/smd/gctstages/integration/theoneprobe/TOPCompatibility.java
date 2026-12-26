package com.smd.gctstages.integration.theoneprobe;

import com.google.common.base.Function;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.apiimpl.providers.DefaultProbeInfoProvider;
import mcjty.theoneprobe.config.Config;
import com.smd.gctstages.core.miningstages.MiningStagesAPI;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.FMLInterModComms;

public class TOPCompatibility implements Function<ITheOneProbe, Void> {

    private static class ProbeHitDataWrapper implements IProbeHitData {
        private final IProbeHitData data;
        private final ItemStack pickBlock;

        public ProbeHitDataWrapper(IProbeHitData data, IBlockState state, World world, EntityPlayer player) {
            this.data = data;
            pickBlock = state.getBlock().getPickBlock(state, new RayTraceResult(data.getHitVec(), data.getSideHit(), data.getPos()), world, data.getPos(), player);
        }

        @Override
        public BlockPos getPos() {
            return data.getPos();
        }

        @Override
        public Vec3d getHitVec() {
            return data.getHitVec();
        }

        @Override
        public EnumFacing getSideHit() {
            return data.getSideHit();
        }

        @Override
        public ItemStack getPickBlock() {
            return pickBlock;
        }
    }

    public static void load() {
        FMLInterModComms.sendFunctionMessage("theoneprobe", "getTheOneProbe", TOPCompatibility.class.getName());
    }

    @Override
    public Void apply(ITheOneProbe input) {
        input.registerBlockDisplayOverride((mode, probeInfo, player, world, state, data) -> {
            // DefaultProbeInfoProviderMixin already resolved the visible state for this player.
            DefaultProbeInfoProvider.showStandardBlockInfo(
                    Config.getRealConfig(),
                    mode,
                    probeInfo,
                    state,
                    state.getBlock(),
                    world,
                    data.getPos(),
                    player,
                    new ProbeHitDataWrapper(data, state, world, player)
            );
            String missingStage = MiningStagesAPI.getMissingStageForVisibleState(player, state);
            if (missingStage != null) {
                probeInfo.text(TextFormatting.RED + "{*gctstages.mining.blocked*} "
                        + TextFormatting.GOLD + missingStage);
            }
            return true;
        });
        return null;
    }
}
