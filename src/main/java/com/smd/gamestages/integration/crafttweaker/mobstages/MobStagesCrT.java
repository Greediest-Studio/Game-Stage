package com.smd.gamestages.integration.crafttweaker.mobstages;

import java.util.function.Consumer;

import com.smd.gamestages.core.mobstages.MobStageInfo;
import com.smd.gamestages.core.mobstages.MobStages;
import com.smd.gamestages.integration.crafttweaker.ScriptAction;
import javax.annotation.Nullable;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.MobStages")
public class MobStagesCrT {

    @ZenMethod
    public static String getStage(String entityId) {
        return MobStages.getStage(entityId, null);
    }

    @ZenMethod
    public static String getStage(String entityId, int dimension) {
        return MobStages.getStage(entityId, dimension);
    }

    @ZenMethod
    public static void addStage (String stage, String entityId) {

        ScriptAction.apply("Adding " + entityId + " to stage " + stage,
                () -> MobStages.getOrCreateStageInfo(stage, entityId));
    }

    @ZenMethod
    public static void addStage (String stage, String entityId, int dimension) {

        ScriptAction.apply("Adding " + entityId + " to stage " + stage + dimensionSuffix(dimension),
                () -> MobStages.getOrCreateStageInfo(stage, entityId, dimension));
    }

    @ZenMethod
    public static void addReplacement (String entityId, String replacementId) {

        setReplacement(entityId, replacementId, null);
    }

    @ZenMethod
    public static void addReplacement (String entityId, String replacementId, int dimension) {

        setReplacement(entityId, replacementId, dimension);
    }

    @ZenMethod
    public static void addRange (String entityId, int range) {

        setRange(entityId, range, null);
    }

    @ZenMethod
    public static void addReplacement (String entityId, int range, int dimension) {

        addRange(entityId, range, dimension);
    }

    @ZenMethod
    public static void addRange (String entityId, int range, int dimension) {

        setRange(entityId, range, dimension);
    }

    @ZenMethod
    public static void toggleSpawner (String entityId, boolean allow) {

        setSpawnersAllowed(entityId, allow, null);
    }

    @ZenMethod
    public static void toggleSpawner (String entityId, boolean allow, int dimension) {

        setSpawnersAllowed(entityId, allow, dimension);
    }

    private static void setReplacement(String entityId, String replacementId, @Nullable Integer dimension) {
        update(entityId, dimension, "Adding a replacement for " + entityId + " to " + replacementId,
                info -> info.setReplacement(replacementId));
    }

    private static void setRange(String entityId, int range, @Nullable Integer dimension) {
        update(entityId, dimension, "Overriding spawn range of " + entityId + " to " + range,
                info -> info.setRange(range));
    }

    private static void setSpawnersAllowed(String entityId, boolean allow, @Nullable Integer dimension) {
        update(entityId, dimension, "Toggling spawners for " + entityId + " to " + allow,
                info -> info.setAllowSpawners(allow));
    }

    private static void update(String entityId, @Nullable Integer dimension, String description,
                               Consumer<MobStageInfo> operation) {
        ScriptAction.apply(description + dimensionSuffix(dimension),
                () -> operation.accept(MobStages.requireStageInfo(entityId, dimension)));
    }

    private static String dimensionSuffix(@Nullable Integer dimension) {
        return dimension == null ? "" : " Dimension: " + dimension;
    }
}
