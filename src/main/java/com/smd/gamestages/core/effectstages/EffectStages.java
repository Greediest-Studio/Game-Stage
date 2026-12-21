package com.smd.gamestages.core.effectstages;

import com.smd.gamestages.StageRules;
import com.smd.gamestages.Tags;
import java.util.Set;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.PotionEvent.PotionApplicableEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@EventBusSubscriber(modid = Tags.MOD_ID)
public final class EffectStages {
    private static final StageRules<ResourceLocation> REQUIRED = new StageRules<>();

    private EffectStages() {}

    public static void addEffectStage(String stage, ResourceLocation effect) {
        REQUIRED.put(effect, stage);
    }

    public static String getStage(ResourceLocation effect) {
        return REQUIRED.get(effect);
    }

    static boolean allows(ResourceLocation effect, Set<String> stages) {
        return REQUIRED.allows(effect, stages);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onApplicable(PotionApplicableEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (REQUIRED.isEmpty() || !(target instanceof EntityPlayer) || target.world.isRemote) return;
        Potion potion = event.getPotionEffect().getPotion();
        if (!potion.isInstant() && !REQUIRED.allows(potion.getRegistryName(), (EntityPlayer) target)) {
            event.setResult(Result.DENY);
        }
    }
}
