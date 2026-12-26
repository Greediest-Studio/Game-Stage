package com.smd.gctstages.integration.tconstruct;

import com.smd.gctstages.GameStages;
import com.smd.gctstages.Stages;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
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
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.modifiers.ModFortify;

public final class TinkerStages {

    public static void register () {

        MinecraftForge.EVENT_BUS.register(new TinkerStages());
        GameStages.COMMAND.addSubcommand(new CommandTconDump());
    }

    @SubscribeEvent
    public void onToolCrafted(ToolCraftingEvent event) {
        TinkerRequirements requirements = new TinkerRequirements(Stages.get(event.getPlayer()));
        requirements.require(TinkerStageRules.GENERAL_CRAFTING_STAGES, "gctstages.tinker.craft");
        ItemStack tool = event.getItemStack();
        requirements.require(TinkerStageRules.TOOL_CRAFTING_STAGES.get(getItemId(tool)),
                "gctstages.tinker.craft_tool", tool::getDisplayName);
        checkParts(requirements, event.getToolParts());
        requirements.cancelIfMissing(event);
    }

    @SubscribeEvent
    public void onToolPartSwap(ToolPartReplaceEvent event) {
        TinkerRequirements requirements = new TinkerRequirements(Stages.get(event.getPlayer()));
        requirements.require(TinkerStageRules.GENERAL_PART_REPLACING_STAGES, "gctstages.tinker.swap");
        checkParts(requirements, event.getToolParts());
        requirements.cancelIfMissing(event);
    }

    private static void checkParts(TinkerRequirements requirements, Iterable<ItemStack> parts) {
        for (ItemStack part : parts) {
            if (part.isEmpty()) continue;
            Material material = TinkerUtil.getMaterialFromStack(part);
            requirements.require(TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier),
                    "gctstages.tinker.material", material::getLocalizedName);
        }
    }

    @SubscribeEvent
    public void onToolPartCrafted(ToolPartCraftingEvent event) {
        TinkerRequirements requirements = new TinkerRequirements(Stages.get(event.getPlayer()));
        requirements.require(TinkerStageRules.GENERAL_PART_BUILDING_STAGES, "gctstages.tinker.build_part");
        Material material = TinkerUtil.getMaterialFromStack(event.getItemStack());
        requirements.require(TinkerStageRules.TOOL_MATERIAL_STAGES.get(material.identifier),
                "gctstages.tinker.part_material", material::getLocalizedName);
        requirements.cancelIfMissing(event);
    }

    @SubscribeEvent
    public void onToolModified(ToolModifyEvent event) {
        TinkerRequirements requirements = new TinkerRequirements(Stages.get(event.getPlayer()));
        requirements.require(TinkerStageRules.GENERAL_MODIFIER_STAGES, "gctstages.tinker.modify");
        for (IModifier modifier : event.getModifiers()) {
            if (modifier instanceof ModFortify) {
                requirements.checkKit(((ModFortify) modifier).material.identifier);
            }
            requirements.require(TinkerStageRules.TOOL_MODIFIER_STAGES.get(modifier.getIdentifier()),
                    "gctstages.tinker.modifier", modifier::getLocalizedName);
        }
        requirements.cancelIfMissing(event);
    }

    // Repairs do not fire ToolModifyEvent. Slot zero holds the tool itself.
    @Nullable
    public static ITextComponent checkStationKits(EntityPlayer player, IInventory station) {
        if (TinkerStageRules.TOOL_MATERIAL_STAGES.isEmpty()) return null;
        TinkerRequirements requirements = new TinkerRequirements(Stages.get(player));
        for (int i = 1; i < station.getSizeInventory(); i++) {
            ItemStack input = station.getStackInSlot(i);
            if (!input.isEmpty() && input.getItem() == TinkerTools.sharpeningKit) {
                requirements.checkKit(TinkerUtil.getMaterialFromStack(input).identifier);
            }
        }
        return requirements.message();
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
