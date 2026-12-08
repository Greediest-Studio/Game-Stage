package net.darkhax.gamestages.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.darkhax.gamestages.addons.hardcoreitemstages.client.LockedItemModels;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemModelMesher.class)
public abstract class ItemModelMesherMixin {

    @Unique
    private static final String GAMESTAGES_LOOKUP = "getItemModel(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/client/renderer/block/model/IBakedModel;";

    @ModifyExpressionValue(method = GAMESTAGES_LOOKUP, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemModelMesher;getItemModel(Lnet/minecraft/item/Item;I)Lnet/minecraft/client/renderer/block/model/IBakedModel;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/ModelManager;getMissingModel()Lnet/minecraft/client/renderer/block/model/IBakedModel;")
    }, require = 2)
    private IBakedModel gamestages$selectCached(IBakedModel model, ItemStack stack) {
        return LockedItemModels.selectCached((ItemModelMesher) (Object) this, stack, model);
    }

    @ModifyExpressionValue(method = GAMESTAGES_LOOKUP, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemMeshDefinition;getModelLocation(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/client/renderer/block/model/ModelResourceLocation;"))
    private ModelResourceLocation gamestages$selectDynamic(ModelResourceLocation location, ItemStack stack) {
        return LockedItemModels.selectDynamic((ItemModelMesher) (Object) this, stack, location);
    }
}
