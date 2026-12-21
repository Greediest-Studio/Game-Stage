package com.smd.gamestages.core;

import java.util.Random;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import com.smd.gamestages.Stages;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.conditions.LootCondition;

public class LootStages implements LootCondition {
    
    private final String stage;
    
    public LootStages(String chanceIn) {
        
        this.stage = chanceIn;
    }
    
    @Override
    public boolean testCondition (Random rand, LootContext context) {
        
        final Entity entityPlayer = context.getKillerPlayer();
        return entityPlayer instanceof EntityPlayer ? Stages.has((EntityPlayer) entityPlayer, this.stage) : false;
    }
    
    public static class Serializer extends LootCondition.Serializer<LootStages> {
        
        public Serializer () {
            
            super(new ResourceLocation("required_stage"), LootStages.class);
        }
        
        @Override
        public void serialize (JsonObject json, LootStages value, JsonSerializationContext context) {
            
            json.addProperty("stage_name", value.stage);
        }
        
        @Override
        public LootStages deserialize (JsonObject json, JsonDeserializationContext context) {
            
            return new LootStages(JsonUtils.getString(json, "stage_name"));
        }
    }
}
