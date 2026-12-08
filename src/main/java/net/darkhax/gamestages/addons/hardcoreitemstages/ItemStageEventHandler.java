package net.darkhax.gamestages.addons.hardcoreitemstages;

import java.util.Arrays;

import net.darkhax.gamestages.GameStageHelper;
import net.darkhax.gamestages.Tags;
import net.darkhax.gamestages.config.Configuration;
import net.darkhax.gamestages.addons.itemstages.ItemStages;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.IRegistry;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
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

	@SubscribeEvent
	public static void onUpdate(LivingUpdateEvent event)
	{
		if (Configuration.hardcoreItemStages.dropUnknownItems)
		{
			EntityLivingBase entity = event.getEntityLiving();
			if (entity != null && entity instanceof EntityPlayer)
			{
				EntityPlayer player = (EntityPlayer) entity;
				if (!player.world.isRemote && !player.isCreative())
				{
					for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++)
					{
						ItemStack stack = player.inventory.getStackInSlot(slot).copy();
						if (!stack.isEmpty())
						{
							String stage = ItemStages.getStage(stack);
							if (stage != null)
							{
								if (!GameStageHelper.hasStage(player, stage))
								{
									player.inventory.setInventorySlotContents(slot, ItemStack.EMPTY);
									player.dropItem(stack, false);
								}
							}
						}
					}
				}
			}
		}
	}

}
