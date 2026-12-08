package net.darkhax.gamestages.addons.recipestages.compat;

import mezz.jei.api.IJeiHelpers;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.IRecipeRegistry;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import net.darkhax.gamestages.addons.recipestages.recipes.RecipeStage;
import net.darkhax.gamestages.config.Configuration;
import net.darkhax.gamestages.event.StagesSyncedEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

@mezz.jei.api.JEIPlugin
public final class JEIPlugin implements IModPlugin {

    static IJeiHelpers jeiHelpers;
    private IRecipeRegistry recipeRegistry;

    @Override
    public void register (IModRegistry registry) {

        jeiHelpers = registry.getJeiHelpers();
        registry.handleRecipes(RecipeStage.class, new StagedRecipeFactory(), VanillaRecipeCategoryUid.CRAFTING);
    }

    @Override
    public void onRuntimeAvailable (IJeiRuntime runtime) {

        if (this.recipeRegistry == null) {
            MinecraftForge.EVENT_BUS.register(this);
            ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(
                    manager -> this.sync(Minecraft.getMinecraft().player));
        }
        this.recipeRegistry = runtime.getRecipeRegistry();
        this.sync(Minecraft.getMinecraft().player);
    }

    @SubscribeEvent
    public void onStagesSynced (StagesSyncedEvent event) {

        this.sync(event.getEntityPlayer());
    }

    @SubscribeEvent
    public void onDisconnect (ClientDisconnectionFromServerEvent event) {

        Minecraft.getMinecraft().addScheduledTask(() -> this.sync(null));
    }

    private void sync (EntityPlayer player) {

        if (this.recipeRegistry == null) {
            return;
        }
        for (final IRecipe recipe : ForgeRegistries.RECIPES) {
            if (recipe instanceof RecipeStage) {
                final IRecipeWrapper wrapper = this.recipeRegistry.getRecipeWrapper(recipe, VanillaRecipeCategoryUid.CRAFTING);
                if (wrapper != null) {
                    if (Configuration.recipeStages.showRecipe || ((RecipeStage) recipe).isUnlocked(player)) {
                        this.recipeRegistry.unhideRecipe(wrapper);
                    }
                    else {
                        this.recipeRegistry.hideRecipe(wrapper);
                    }
                }
            }
        }
    }
}
