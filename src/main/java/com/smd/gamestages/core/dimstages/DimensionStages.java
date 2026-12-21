package com.smd.gamestages.core.dimstages;

import com.smd.gamestages.StageRules;
import com.smd.gamestages.Tags;
import com.smd.gamestages.Stages;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@EventBusSubscriber(modid = Tags.MOD_ID)
public final class DimensionStages {

    private static final StageRules<Integer> REQUIRED_STAGES = new StageRules<>();

    public static void addDimensionStage (String stage, int dimension) {

        REQUIRED_STAGES.put(dimension, stage);
    }

    public static String getStage(int dimension) {
        return REQUIRED_STAGES.get(dimension);
    }

    @SubscribeEvent
    public static void onDimensionTravel (EntityTravelToDimensionEvent event) {

        final Entity entity = event.getEntity();
        final String requiredStage = REQUIRED_STAGES.get(event.getDimension());
        if (requiredStage == null || entity.getEntityWorld().isRemote) {
            return;
        }

        final Entity responsible = getResponsibleEntity(entity);
        if (responsible instanceof EntityPlayer && !Stages.has((EntityPlayer) responsible, requiredStage)) {
            event.setCanceled(true);
        }
    }

    private static Entity getResponsibleEntity (Entity entity) {

        if (entity instanceof EntityPlayer) {
            return entity;
        }
        if (entity instanceof EntityThrowable) {
            return ((EntityThrowable) entity).getThrower();
        }
        if (entity instanceof EntityItem) {
            final String thrower = ((EntityItem) entity).getThrower();
            return thrower == null || thrower.isEmpty() ? null : entity.getEntityWorld().getPlayerEntityByName(thrower);
        }
        if (entity instanceof EntityArrow) {
            return ((EntityArrow) entity).shootingEntity;
        }
        return null;
    }
}
