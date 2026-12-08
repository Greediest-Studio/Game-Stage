package net.darkhax.gamestages.addons.hardcoreitemstages;

import java.util.Arrays;

import net.darkhax.gamestages.Tags;
import net.darkhax.gamestages.config.Configuration;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.registry.IRegistry;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.darkhax.gamestages.addons.hardcoreitemstages.client.HardcoreItemStageModel;

@EventBusSubscriber(modid = Tags.MOD_ID)
public class ItemStageEventHandler
{

	@SideOnly(Side.CLIENT)
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onModelBakeEvent(ModelBakeEvent event)
	{
		if (Configuration.hardcoreItemStages.hideUnknownItems)
		{
			IRegistry<ModelResourceLocation, IBakedModel> registry = event.getModelRegistry();

			for (ModelResourceLocation key : registry.getKeys())
			{
				IBakedModel original = registry.getObject(key);

				if (original == null || isExcluded(key.getNamespace() + ":" + key.getPath()) || (Loader.isModLoaded("ctm") && CTMCompat.isCTM(original)))
					continue;

				IBakedModel model = new HardcoreItemStageModel(original);

				registry.putObject(key, model);
			}
		}

	}

	@SideOnly(Side.CLIENT)
	public static boolean isExcluded(String itemId)
	{
		return Arrays.asList(Configuration.hardcoreItemStages.excludedItemsModels).contains(itemId);
	}

}
