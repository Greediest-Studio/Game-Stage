package com.smd.gamestages.core.itemstages.client;

import java.util.function.Predicate;
import javax.annotation.Nullable;

import com.smd.gamestages.Stages;
import com.smd.gamestages.Tags;
import com.smd.gamestages.core.itemstages.ItemStages;
import com.smd.gamestages.config.Configuration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ItemModelMesherForge;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class LockedItemModels {

    private static final ModelResourceLocation UNKNOWN = new ModelResourceLocation(Tags.MOD_ID + ":unknown", "inventory");
    private static ResourceLocation[] exclusions = new ResourceLocation[0];
    private static Predicate<IBakedModel> preserveModel;

    private LockedItemModels() {}

    public static void register(@Nullable Predicate<IBakedModel> modelExclusion) {
        ModelBakery.registerItemVariants(Items.AIR, UNKNOWN);
        preserveModel = modelExclusion;
        String[] configured = Configuration.hardcoreItemStages.excludedItemsModels;
        exclusions = new ResourceLocation[configured.length];
        for (int i = 0; i < configured.length; i++) {
            exclusions[i] = new ResourceLocation(configured[i]);
        }
    }

    public static IBakedModel selectCached(ItemModelMesher mesher, ItemStack stack, IBakedModel model) {
        if (model == null || !isLocked(stack) || (preserveModel != null && preserveModel.test(model))) {
            return model;
        }
        if (exclusions.length != 0 && mesher instanceof ItemModelMesherForge && isExcluded(((ItemModelMesherForge) mesher).getLocation(stack))) {
            return model;
        }
        return mesher.getModelManager().getModel(UNKNOWN);
    }

    public static ModelResourceLocation selectDynamic(ItemModelMesher mesher, ItemStack stack, ModelResourceLocation location) {
        // Use the key the mesh definition actually returned. Calling it again can pick a different variant.
        if (!isLocked(stack) || isExcluded(location)
                || (preserveModel != null && preserveModel.test(mesher.getModelManager().getModel(location)))) {
            return location;
        }
        return UNKNOWN;
    }

    private static boolean isLocked(ItemStack stack) {
        if (!Configuration.hardcoreItemStages.hideUnknownItems || stack.isEmpty()) {
            return false;
        }
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (player == null) {
            return false;
        }
        String stage = ItemStages.getStage(stack);
        return stage != null && !isExcluded(stack.getItem().getRegistryName()) && !Stages.has(player, stage);
    }

    private static boolean isExcluded(ResourceLocation id) {
        if (id == null) {
            return false;
        }
        for (ResourceLocation excluded : exclusions) {
            if (excluded.getNamespace().equals(id.getNamespace()) && excluded.getPath().equals(id.getPath())) {
                return true;
            }
        }
        return false;
    }
}
