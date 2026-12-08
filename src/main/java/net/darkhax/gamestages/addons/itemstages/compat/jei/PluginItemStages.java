package net.darkhax.gamestages.addons.itemstages.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import mezz.jei.Internal;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.IRecipeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.IIngredientBlacklist;
import mezz.jei.api.ingredients.IIngredientRegistry;
import mezz.jei.api.ingredients.VanillaTypes;
import net.darkhax.gamestages.GameStageHelper;
import net.darkhax.gamestages.addons.itemstages.ConfigurationHandler;
import net.darkhax.gamestages.addons.itemstages.ItemStages;
import net.darkhax.gamestages.addons.itemstages.commands.CommandDumpJeiStages;
import net.darkhax.gamestages.event.StagesSyncedEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@JEIPlugin
public class PluginItemStages implements IModPlugin {

    public static IIngredientBlacklist blacklist;
    public static IIngredientRegistry ingredientRegistry;
    public static IRecipeRegistry recipeRegistry;
    private static final List<ItemStack> hiddenItems = new ArrayList<>();

    @Override
    public void register (IModRegistry registry) {

        blacklist = registry.getJeiHelpers().getIngredientBlacklist();
        ingredientRegistry = registry.getIngredientRegistry();
        hiddenItems.clear();

    }

    @SideOnly(Side.CLIENT)
    public static void registerClientHooks () {

        ClientCommandHandler.instance.registerCommand(new CommandDumpJeiStages());
        MinecraftForge.EVENT_BUS.register(PluginItemStages.class);
        ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(listener -> {
            ItemStages.LOG.info("Resyncing JEI info.");
            syncHiddenItems(Minecraft.getMinecraft().player);
        });
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onStagesSynced (StagesSyncedEvent event) {

        syncHiddenItems(event.getEntityPlayer());
    }

    @SideOnly(Side.CLIENT)
    public static void syncHiddenItems (EntityPlayer player) {

        if (player != null && player.getEntityWorld().isRemote && ingredientRegistry != null && ConfigurationHandler.hideRestrictionsInJEI) {

            // JEI only allows blacklisting from the main client thread.
            if (!Minecraft.getMinecraft().isCallingFromMinecraftThread()) {

                // Reschedules the sync to the correct thread.
                Minecraft.getMinecraft().addScheduledTask( () -> syncHiddenItems(player));
                return;
            }

            final long time = System.currentTimeMillis();

            final Collection<ItemStack> itemBlacklist = new ArrayList<>();
            final Collection<ItemStack> itemWhitelist = new ArrayList<>();
            final Collection<FluidStack> fluidBlacklist = new ArrayList<>();
            final Collection<FluidStack> fluidWhitelist = new ArrayList<>();

            hiddenItems.removeIf(stack -> {
                if (isLocked(player, stack)) {
                    return false;
                }
                itemWhitelist.add(stack);
                return true;
            });

            for (final ItemStack stack : ingredientRegistry.getAllIngredients(VanillaTypes.ITEM)) {
                if (isLocked(player, stack)) {
                    itemBlacklist.add(stack);
                }
            }

            for (final String key : ItemStages.FLUID_STAGES.keySet()) {

                if (GameStageHelper.hasStage(player, key)) {

                    fluidWhitelist.addAll(ItemStages.FLUID_STAGES.get(key));
                }

                else {

                    fluidBlacklist.addAll(ItemStages.FLUID_STAGES.get(key));
                }
            }

            if (!itemBlacklist.isEmpty()) {

                hiddenItems.addAll(itemBlacklist);
                ingredientRegistry.removeIngredientsAtRuntime(VanillaTypes.ITEM, itemBlacklist);
            }

            if (!itemWhitelist.isEmpty()) {

                ingredientRegistry.addIngredientsAtRuntime(VanillaTypes.ITEM, itemWhitelist);
            }

            if (!fluidBlacklist.isEmpty()) {

                ingredientRegistry.removeIngredientsAtRuntime(VanillaTypes.FLUID, fluidBlacklist);
            }

            if (!fluidWhitelist.isEmpty()) {

                ingredientRegistry.addIngredientsAtRuntime(VanillaTypes.FLUID, fluidWhitelist);
            }

            final IRecipeRegistry recipeManager = Internal.getRuntime().getRecipeRegistry();

            for (final String categoryStage : ItemStages.recipeCategoryStages.keySet()) {

                final boolean hasStage = GameStageHelper.hasStage(player, categoryStage);

                for (final String category : ItemStages.recipeCategoryStages.get(categoryStage)) {

                    if (hasStage) {

                        recipeManager.unhideRecipeCategory(category);
                    }

                    else {

                        recipeManager.hideRecipeCategory(category);
                    }
                }
            }

            ItemStages.LOG.info("Finished JEI Sync, took " + (System.currentTimeMillis() - time) + "ms. " + itemBlacklist.size() + " hidden, " + itemWhitelist.size() + " shown.");
        }
    }

    private static boolean isLocked (EntityPlayer player, ItemStack stack) {

        final String stage = ItemStages.getStage(stack);
        return stage != null && !GameStageHelper.hasStage(player, stage);
    }
}
