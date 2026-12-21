package com.smd.gctstages.integration.tconstruct;

import com.smd.gctstages.Stages;
import com.smd.gctstages.GameStages;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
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

        if (!TinkerStageRules.GENERAL_CRAFTING_STAGES.isEmpty() && !Stages.any(event.getPlayer(), TinkerStageRules.GENERAL_CRAFTING_STAGES)) {

            event.setCanceled("You can not craft any Tinkers Construct tools at this time. Further progression is needed.");
            return;
        }

        if (TinkerStageRules.TOOL_CRAFTING_STAGES.containsKey(itemId) && !Stages.any(event.getPlayer(), TinkerStageRules.TOOL_CRAFTING_STAGES.get(itemId))) {

            event.setCanceled("You can not craft the " + event.getItemStack().getDisplayName() + " at this time. Further progression is needed.");
            return;
        }

        for (final ItemStack part : event.getToolParts()) {

            if (!part.isEmpty()) {

                final Material material = TinkerUtil.getMaterialFromStack(part);

                if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !Stages.any(event.getPlayer(), TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {

                    event.setCanceled("You can not use the " + part.getDisplayName() + " in tools yet. Further progression is needed for " + material.getLocalizedName() + " tools.");
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public void onToolPartSwap (ToolPartReplaceEvent event) {

        if (!TinkerStageRules.GENERAL_PART_REPLACING_STAGES.isEmpty() && !Stages.any(event.getPlayer(), TinkerStageRules.GENERAL_PART_REPLACING_STAGES)) {

            event.setCanceled("You can not swap any tool parts at this time. Further progression is needed.");
            return;
        }

        for (final ItemStack part : event.getToolParts()) {

            if (!part.isEmpty()) {

                final Material material = TinkerUtil.getMaterialFromStack(part);

                if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !Stages.any(event.getPlayer(), TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {

                    event.setCanceled("You can not use the " + part.getDisplayName() + " for tools yet. Further progression is needed.");
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public void onToolPartCrafted (ToolPartCraftingEvent event) {

        final Material material = TinkerUtil.getMaterialFromStack(event.getItemStack());

        if (!TinkerStageRules.GENERAL_PART_BUILDING_STAGES.isEmpty() && !Stages.any(event.getPlayer(), TinkerStageRules.GENERAL_PART_BUILDING_STAGES)) {

            event.setCanceled("You can not build any tool parts at this time. Further progression is needed.");
            return;
        }

        if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !Stages.any(event.getPlayer(), TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {

            event.setCanceled("You can not make parts from " + material.getLocalizedName() + " yet. Further progression is needed.");
            return;
        }
    }

    @SubscribeEvent
    public void onToolModified (ToolModifyEvent event) {

        if (!TinkerStageRules.GENERAL_MODIFIER_STAGES.isEmpty() && !Stages.any(event.getPlayer(), TinkerStageRules.GENERAL_MODIFIER_STAGES)) {

            event.setCanceled("You can not apply any tool modifiers at this time. Further progression is needed.");
            return;
        }

        for (final IModifier modifier : event.getModifiers()) {

            if (TinkerStageRules.TOOL_MODIFIER_STAGES.containsKey(modifier.getIdentifier()) && !Stages.any(event.getPlayer(), TinkerStageRules.TOOL_MODIFIER_STAGES.get(modifier.getIdentifier()))) {

                event.setCanceled("You can not apply the " + modifier.getLocalizedName() + " modifier at this time. Further progression is needed.");
                return;
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {

        if (event.phase != TickEvent.Phase.START || event.side != Side.SERVER) return;
        boolean checkType = !TinkerStageRules.TOOL_CRAFTING_STAGES.isEmpty();
        boolean checkMaterials = !TinkerStageRules.TOOL_MATERIAL_STAGES.isEmpty();
        boolean checkModifiers = !TinkerStageRules.TOOL_MODIFIER_STAGES.isEmpty();
        if (!checkType && !checkMaterials && !checkModifiers) return;

        EntityPlayer player = event.player;
        ItemStack stack = player.getHeldItemMainhand();
        if (stack.isEmpty()) return;
        net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
        checkMaterials = checkMaterials && tag != null && tag.hasKey("Base", 10)
                && tag.getCompoundTag("Base").hasKey("Materials", 9);
        checkModifiers = checkModifiers && tag != null && tag.hasKey("Modifiers", 9);
        String itemId = checkType ? getItemId(stack) : null;
        checkType = checkType && TinkerStageRules.TOOL_CRAFTING_STAGES.containsKey(itemId);
        if (!checkType && !checkMaterials && !checkModifiers) return;

        Set<String> stageData = Stages.get(player);
        if (checkType && !Stages.any(stageData, TinkerStageRules.TOOL_CRAFTING_STAGES.get(itemId))) {
            player.sendMessage(new TextComponentString("You dropped the " + stack.getDisplayName() + "! Further progression is needed to wield this type of tool."));
            player.dropItem(true);
            return;
        }

        if (checkMaterials) {
            for (Material material : TinkerUtil.getMaterialsFromTagList(TagUtil.getBaseMaterialsTagList(stack))) {
                if (TinkerStageRules.TOOL_MATERIAL_STAGES.containsKey(material.identifier) && !Stages.any(stageData, TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier))) {
                    player.sendMessage(new TextComponentString("You dropped the " + stack.getDisplayName() + "! Further progression is needed to wield " + material.getLocalizedName() + " tools."));
                    player.dropItem(true);
                    return;
                }
            }
        }

        if (checkModifiers) {
            for (IModifier modifier : TinkerUtil.getModifiers(stack)) {
                if (TinkerStageRules.TOOL_MODIFIER_STAGES.containsKey(modifier.getIdentifier()) && !Stages.any(stageData, TinkerStageRules.TOOL_MODIFIER_STAGES.get(modifier.getIdentifier()))) {
                    player.sendMessage(new TextComponentString("You dropped the " + stack.getDisplayName() + "! Further progression is needed to use the " + modifier.getLocalizedName() + " modifier."));
                    player.dropItem(true);
                    return;
                }
            }
        }
    }

    private static String getItemId (ItemStack stack) {

        return stack.isEmpty() ? "" : String.valueOf(stack.getItem().getRegistryName());
    }
}
