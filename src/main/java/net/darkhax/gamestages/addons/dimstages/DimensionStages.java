package net.darkhax.gamestages.addons.dimstages;

import java.util.HashMap;
import java.util.Map;

import net.darkhax.gamestages.GameStageHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class DimensionStages {

    private static final Map<Integer, String> REQUIRED_STAGES = new HashMap<>();

    public static void register () {

        MinecraftForge.EVENT_BUS.register(new DimensionStages());
    }

    public static void addDimensionStage (String stage, int dimension) {

        REQUIRED_STAGES.put(dimension, stage);
    }

    @SubscribeEvent
    public void onDimensionTravel (EntityTravelToDimensionEvent event) {

        final Entity entity = event.getEntity();
        final String requiredStage = REQUIRED_STAGES.get(event.getDimension());
        if (requiredStage == null || requiredStage.isEmpty() || entity.getEntityWorld().isRemote) {
            return;
        }

        final Entity responsible = getResponsibleEntity(entity);
        if (responsible instanceof EntityPlayer && !GameStageHelper.hasStage((EntityPlayer) responsible, requiredStage)) {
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
