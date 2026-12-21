package com.smd.gamestages.core.mobstages;

import com.smd.gamestages.StageRegistry;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.smd.gamestages.Stages;
import com.smd.gamestages.GameStages;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class MobStages {

    private static final Map<String, MobStageInfo> GLOBAL_STAGES = new HashMap<>();
    private static final Map<String, Map<Integer, MobStageInfo>> DIMENSION_STAGES = new HashMap<>();

    public static void register () {

        MinecraftForge.EVENT_BUS.register(new MobStages());
    }

    public static MobStageInfo getOrCreateStageInfo (String stage, String entityId) {

        String name = StageRegistry.validate(stage);
        MobStageInfo info = GLOBAL_STAGES.computeIfAbsent(entityId, id -> new MobStageInfo(StageRegistry.register(name), id));
        StageRegistry.warnConflict(entityId, info.getStage(), name);
        return info;
    }

    public static MobStageInfo getOrCreateStageInfo (String stage, String entityId, int dimension) {

        String name = StageRegistry.validate(stage);
        MobStageInfo info = DIMENSION_STAGES.computeIfAbsent(entityId, id -> new HashMap<>())
                .computeIfAbsent(dimension, dimensionId -> new MobStageInfo(StageRegistry.register(name), entityId, dimensionId));
        StageRegistry.warnConflict(entityId + " in dimension " + dimension, info.getStage(), name);
        return info;
    }

    public static String getStage(String entityId, Integer dimension) {
        MobStageInfo info = dimension == null ? GLOBAL_STAGES.get(entityId) : getStageInfo(entityId, dimension);
        return info == null ? null : info.getStage();
    }

    public static MobStageInfo requireStageInfo (String entityId, Integer dimension) {

        final MobStageInfo info = dimension == null ? GLOBAL_STAGES.get(entityId) : getDimensionStage(entityId, dimension);
        if (info == null) {
            throw new IllegalArgumentException("Stage " + entityId + " with mods.MobStages.addStage first"
                    + (dimension == null ? "" : " in dimension " + dimension));
        }
        return info;
    }

    private static MobStageInfo getDimensionStage (String entityId, int dimension) {

        return DIMENSION_STAGES.getOrDefault(entityId, Collections.emptyMap()).get(dimension);
    }

    static MobStageInfo getStageInfo (String entityId, int dimension) {

        final MobStageInfo dimensional = getDimensionStage(entityId, dimension);
        return dimensional != null ? dimensional : GLOBAL_STAGES.get(entityId);
    }

    public static void validateRules () {

        GLOBAL_STAGES.values().forEach(info -> validateRule(info, "global"));
        DIMENSION_STAGES.values().forEach(rules -> rules.forEach((dimension, info) -> validateRule(info, "dimension " + dimension)));
    }

    private static void validateRule (MobStageInfo info, String scope) {

        if (!isRegisteredEntity(info.getEntityId())) {
            GameStages.LOGGER.error("MobStages: unknown entity {} ({})", info.getEntityId(), scope);
        }
        if (!info.getReplacement().isEmpty() && !isRegisteredEntity(info.getReplacement())) {
            GameStages.LOGGER.error("MobStages: unknown replacement {} for {} ({})", info.getReplacement(), info.getEntityId(), scope);
        }
    }

    private static boolean isRegisteredEntity (String entityId) {

        try {
            return ForgeRegistries.ENTITIES.containsKey(new ResourceLocation(entityId));
        }
        catch (IllegalArgumentException exception) {
            return false;
        }
    }

    @SubscribeEvent
    public void checkSpawn (CheckSpawn event) {

        if (event.getWorld().isRemote || (GLOBAL_STAGES.isEmpty() && DIMENSION_STAGES.isEmpty())) {
            return;
        }

        final ResourceLocation id = EntityList.getKey(event.getEntity());
        if (id == null) {
            return;
        }

        final MobStageInfo info = getStageInfo(id.toString(), event.getEntity().dimension);
        if (info == null || (event.isSpawner() && info.allowSpawners())) {
            return;
        }

        final double range = info.getRange();
        if (range > 0) {
            for (final EntityPlayer player : event.getWorld().playerEntities) {
                if (player.getDistanceSq(event.getEntity()) < range * range && Stages.has(player, info.getStage())) {
                    return;
                }
            }
        }

        event.setResult(Result.DENY);
        if (!info.getReplacement().isEmpty()) {
            try {
                final Entity replacement = EntityList.createEntityByIDFromName(new ResourceLocation(info.getReplacement()), event.getWorld());
                if (replacement != null) {
                    replacement.setPosition(event.getX(), event.getY(), event.getZ());
                    if (event.getWorld().spawnEntity(replacement)) {
                        event.getEntity().setDead();
                    }
                }
            }
            catch (RuntimeException exception) {
                GameStages.LOGGER.trace("MobStages: failed to spawn replacement " + info.getReplacement(), exception);
            }
        }
    }
}
