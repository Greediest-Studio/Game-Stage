package com.smd.gamestages.util;

import javax.annotation.Nonnull;

import com.smd.gamestages.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class BlockUtils {

    private static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);

    private BlockUtils() {
    }

    public static float getModifiedBreakSpeed (float desiredBreakSpeed, float currentHardness, boolean canHarvest) {

        float speed = desiredBreakSpeed;
        speed *= currentHardness;
        speed *= canHarvest ? 30f : 100f;
        return speed;
    }

    public static boolean canHarvestSafely (IBlockState state, EntityPlayer player) {

        try {

            final Block block = state.getBlock();

            if (state.getMaterial().isToolNotRequired()) {

                return true;
            }

            final ItemStack stack = player.getHeldItemMainhand();
            final String tool = block.getHarvestTool(state);

            if (stack.isEmpty() || tool == null) {

                return player.canHarvestBlock(state);
            }

            final int toolLevel = stack.getItem().getHarvestLevel(stack, tool, player, state);

            if (toolLevel < 0) {

                return player.canHarvestBlock(state);
            }

            return toolLevel >= block.getHarvestLevel(state);
        }

        catch (final Exception e) {

            LOGGER.trace("Error checking harvest for " + state.toString(), e);
            return false;
        }
    }

    public static float getHardnessSafely (IBlockState state, World world, BlockPos pos) {

        try {

            return state.getBlock().getBlockHardness(state, world, pos);
        }

        catch (final Exception e) {

            LOGGER.trace("Error checking hardness for " + state.toString(), e);
            // TODO better fallback code
            return 99999f;
        }
    }

    public static float blockStrengthSafely (@Nonnull IBlockState state, @Nonnull EntityPlayer player, @Nonnull World world, @Nonnull BlockPos pos) {

        try {

            final float hardness = getHardnessSafely(state, world, pos);

            if (hardness <= 0f) {

                return 0;
            }

            return player.getDigSpeed(state, pos) / hardness / (canHarvestSafely(state, player) ? 30f : 100f);
        }

        catch (final Exception e) {

            LOGGER.trace("Exception getting block strength! " + state.toString(), e);
            return 99999f;
        }
    }

    public static float getBreakSpeedToMatch (IBlockState current, IBlockState target, World world, EntityPlayer player, BlockPos pos) {

        final float currentHardness = current.getBlockHardness(world, pos);
        final boolean currentCanHarvest = canHarvestSafely(current, player);
        final float targetSpeed = blockStrengthSafely(target, player, world, pos);
        final float currentSpeed = getModifiedBreakSpeed(targetSpeed, currentHardness, currentCanHarvest);
        return targetSpeed <= 0f ? 1f : currentSpeed;
    }

    public static void dropBlockSafely (World world, EntityPlayer player, BlockPos pos, IBlockState state) {

        try {

            state.getBlock().harvestBlock(world, player, pos, state, world.getTileEntity(pos), player.getHeldItemMainhand());
        }

        catch (final Exception e) {

            LOGGER.trace("Could not harvest block!", e);
        }
    }
}
