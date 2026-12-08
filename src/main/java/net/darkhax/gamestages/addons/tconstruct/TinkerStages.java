package net.darkhax.gamestages.addons.tconstruct;

import net.darkhax.gamestages.GameStageHelper;
import net.darkhax.gamestages.GameStages;
import net.darkhax.gamestages.data.IStageData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.library.events.TinkerCraftingEvent.ToolCraftingEvent;
import slimeknights.tconstruct.library.events.TinkerCraftingEvent.ToolModifyEvent;
import slimeknights.tconstruct.library.events.TinkerCraftingEvent.ToolPartCraftingEvent;
import slimeknights.tconstruct.library.events.TinkerCraftingEvent.ToolPartReplaceEvent;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.modifiers.IModifier;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.library.utils.TinkerUtil;

public final class TinkerStages {

    public static void register () {

        MinecraftForge.EVENT_BUS.register(new TinkerStages());
        GameStages.COMMAND.addSubcommand(new CommandTconDump());
    }

    @SubscribeEvent
    public void onToolCrafted (ToolCraftingEvent event) {

        final String itemId = getItemId(event.getItemStack());

        if (!TinkerStageRules.GENERAL_CRAFTING_STAGES.isEmpty() && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.GENERAL_CRAFTING_STAGES)) {

            event.setCanceled("You can not craft any Tinkers Construct tools at this time. Further progression is needed.");
            return;
        }

        if (TinkerStageRules.TOOL_CRAFTING_STAGES.containsKey(itemId) && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.TOOL_CRAFTING_STAGES.get(itemId))) {

            event.setCanceled("You can not craft the " + event.getItemStack().getDisplayName() + " at this time. Further progression is needed.");
            return;
        }

        for (final ItemStack part : event.getToolParts()) {

            if (!part.isEmpty()) {

                final Material material = TinkerUtil.getMaterialFromStack(part);

                if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {

                    event.setCanceled("You can not use the " + part.getDisplayName() + " in tools yet. Further progression is needed for " + material.getLocalizedName() + " tools.");
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public void onToolPartSwap (ToolPartReplaceEvent event) {

        if (!TinkerStageRules.GENERAL_PART_REPLACING_STAGES.isEmpty() && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.GENERAL_PART_REPLACING_STAGES)) {

            event.setCanceled("You can not swap any tool parts at this time. Further progression is needed.");
            return;
        }

        for (final ItemStack part : event.getToolParts()) {

            if (!part.isEmpty()) {

                final Material material = TinkerUtil.getMaterialFromStack(part);

                if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {

                    event.setCanceled("You can not use the " + part.getDisplayName() + " for tools yet. Further progression is needed.");
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public void onToolPartCrafted (ToolPartCraftingEvent event) {

        final Material material = TinkerUtil.getMaterialFromStack(event.getItemStack());

        if (!TinkerStageRules.GENERAL_PART_BUILDING_STAGES.isEmpty() && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.GENERAL_PART_BUILDING_STAGES)) {

            event.setCanceled("You can not build any tool parts at this time. Further progression is needed.");
            return;
        }

        if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {

            event.setCanceled("You can not make parts from " + material.getLocalizedName() + " yet. Further progression is needed.");
            return;
        }
    }

    @SubscribeEvent
    public void onToolModified (ToolModifyEvent event) {

        if (!TinkerStageRules.GENERAL_MODIFIER_STAGES.isEmpty() && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.GENERAL_MODIFIER_STAGES)) {

            event.setCanceled("You can not apply any tool modifiers at this time. Further progression is needed.");
            return;
        }

        for (final IModifier modifier : event.getModifiers()) {

            if (TinkerStageRules.TOOL_MODIFIER_STAGES.containsKey(modifier.getIdentifier()) && !GameStageHelper.hasAnyOf(event.getPlayer(), TinkerStageRules.TOOL_MODIFIER_STAGES.get(modifier.getIdentifier()))) {

                event.setCanceled("You can not apply the " + modifier.getLocalizedName() + " modifier at this time. Further progression is needed.");
                return;
            }
        }
    }

    @SubscribeEvent
    public void onLivingUpdate (LivingUpdateEvent event) {

        if (event.getEntityLiving() instanceof EntityPlayer && !event.getEntityLiving().world.isRemote) {

            final EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            final IStageData stageData = GameStageHelper.getPlayerData(player);
            final ItemStack stack = player.getHeldItemMainhand();

            final String itemId = getItemId(stack);

            if (stageData != null && !stack.isEmpty()) {

                if (TinkerStageRules.TOOL_CRAFTING_STAGES.containsKey(itemId) && !GameStageHelper.hasAnyOf(player, stageData, TinkerStageRules.TOOL_CRAFTING_STAGES.get(itemId))) {

                    player.sendMessage(new TextComponentString("You dropped the " + stack.getDisplayName() + "! Further progression is needed to wield this type of tool."));
                    player.dropItem(true);
                    return;
                }

                for (final Material material : TinkerUtil.getMaterialsFromTagList(TagUtil.getBaseMaterialsTagList(stack))) {

                    if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !GameStageHelper.hasAnyOf(player, stageData, TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {

                        player.sendMessage(new TextComponentString("You dropped the " + stack.getDisplayName() + "! Further progression is needed to wield " + material.getLocalizedName() + " tools."));
                        player.dropItem(true);
                        return;
                    }
                }

                for (final IModifier modifier : TinkerUtil.getModifiers(stack)) {

                    if (TinkerStageRules.TOOL_MODIFIER_STAGES.containsKey(modifier.getIdentifier()) && !GameStageHelper.hasAnyOf(player, stageData, TinkerStageRules.TOOL_MODIFIER_STAGES.get(modifier.getIdentifier()))) {

                        player.sendMessage(new TextComponentString("You dropped the " + stack.getDisplayName() + "! Further progression is needed to use the " + modifier.getLocalizedName() + " modifier."));
                        player.dropItem(true);
                        return;
                    }
                }
            }
        }
    }

    private static String getItemId (ItemStack stack) {

        return stack.isEmpty() ? "" : String.valueOf(stack.getItem().getRegistryName());
    }
}
