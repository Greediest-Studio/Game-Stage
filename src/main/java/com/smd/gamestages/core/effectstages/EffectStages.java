package com.smd.gamestages.core.effectstages;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.smd.gamestages.StageRegistry;
import com.smd.gamestages.Stages;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.PotionEvent.PotionApplicableEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class EffectStages {
    private static final Map<ResourceLocation, String> REQUIRED = new HashMap<>();

    private EffectStages() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new EffectStages());
    }

    public static void addEffectStage(String stage, ResourceLocation effect) {
        Objects.requireNonNull(effect, "Missing potion effect ID");
        String name = StageRegistry.register(stage);
        StageRegistry.warnConflict(effect, REQUIRED.put(effect, name), name);
    }

    public static String getStage(ResourceLocation effect) {
        return REQUIRED.get(effect);
    }

    static boolean allows(ResourceLocation effect, Set<String> stages) {
        String required = getStage(effect);
        return required == null || stages.contains(required);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onApplicable(PotionApplicableEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (REQUIRED.isEmpty() || !(target instanceof EntityPlayer) || target.world.isRemote) return;
        Potion potion = event.getPotionEffect().getPotion();
        if (!potion.isInstant() && !allows(potion.getRegistryName(), Stages.get((EntityPlayer) target))) {
            event.setResult(Result.DENY);
        }
    }
}
