package net.darkhax.gamestages.addons.tieredtooltips;

import net.darkhax.gamestages.GameStageHelper;
import net.darkhax.gamestages.addons.itemstages.ItemStages;
import net.darkhax.gamestages.config.Configuration;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class TieredTooltipsClient {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltipColor (RenderTooltipEvent.Color event) {
        final String stage = ItemStages.getStage(event.getStack());
        final TieredTooltipsCrT.Colors colors = TieredTooltipsCrT.getColors(stage);
        if (colors == null) {
            return;
        }

        if (Configuration.tieredTooltips.respectLockedStages) {
            final EntityPlayer player = Minecraft.getMinecraft().player;
            if (player == null || !GameStageHelper.hasStage(player, stage)) {
                return;
            }
        }

        event.setBackground(colors.background);
        event.setBorderStart(colors.borderStart);
        event.setBorderEnd(colors.borderEnd);
    }
}
