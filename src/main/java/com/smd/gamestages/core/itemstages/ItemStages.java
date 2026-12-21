package com.smd.gamestages.core.itemstages;

import com.smd.gamestages.StageRegistry;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Map;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import com.smd.gamestages.GameStages;
import com.smd.gamestages.util.ItemStackMap;
import com.smd.gamestages.Stages;
import com.smd.gamestages.config.Configuration;
import com.smd.gamestages.util.ItemStackMatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemStages {

    public static final org.apache.logging.log4j.Logger LOG = GameStages.LOGGER;

    public static final ItemStageIndex ITEM_STAGES = new ItemStageIndex();
    public static final ItemStackMap<String> CUSTOM_NAMES = new ItemStackMap<>(ItemStackMatcher.INSTANCE);

    public static final ListMultimap<String, FluidStack> FLUID_STAGES = ArrayListMultimap.create();
    public static final Map<EnchantmentData, String> ENCHANT_STAGES = new HashMap<>();
    public static final ListMultimap<String, String> tooltipStages = ArrayListMultimap.create();

    public static void stageEnchantment(String stage, EnchantmentData enchantment) {
        ItemStack book = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:enchanted_book")));
        ItemEnchantedBook.addEnchantment(book, enchantment);
        stage = StageRegistry.validate(stage);
        ENCHANT_STAGES.put(enchantment, stage);
        ITEM_STAGES.put(book, stage);
    }

    public static String getStage (ItemStack stack) {

        return ITEM_STAGES.get(stack);
    }

    public static String getEnchantStage (ItemStack stack) {

        if (!stack.isEmpty()) {

            Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(stack);

            for (final Entry<Enchantment, Integer> enchant : map.entrySet()) {

                for (final Entry<EnchantmentData, String> enchantStage : ENCHANT_STAGES.entrySet()) {

                    if (enchantStage.getKey().enchantment == enchant.getKey() && enchantStage.getKey().enchantmentLevel == enchant.getValue()) {

                        return enchantStage.getValue();
                    }
                }
            }
        }

        return null;
    }

    private static String getUnfamiliarName (ItemStack stack) {

        return CUSTOM_NAMES.containsKey(stack) ? CUSTOM_NAMES.get(stack) : "Unfamiliar Item";
    }

    public static void sendDropMessage (EntityPlayer player, ItemStack stack) {

        player.sendStatusMessage(new TextComponentTranslation(TRANSLATE_DROP, getUnfamiliarName(stack)), false);
    }

    private static void sendAttackFailMessage (EntityPlayer player, ItemStack stack) {

        player.sendStatusMessage(new TextComponentTranslation(TRANSLATE_ATTACK, stack.getDisplayName()), false);
    }

    @SubscribeEvent
    public void onPlayerDig (BreakSpeed event) {

        if (!Configuration.itemStages.allowInteractRestricted && !event.getEntityPlayer().isCreative()) {

            ItemStack heldItem = event.getEntityPlayer().getHeldItemMainhand();

            final String stage = getStage(heldItem);

            final String enchantStage = getEnchantStage(heldItem);

            if ((stage != null && !Stages.has(event.getEntityPlayer(), stage)) ||
                    (enchantStage != null && !Stages.has(event.getEntityPlayer(), enchantStage))) {

                event.setNewSpeed(-1f);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerAttack (AttackEntityEvent event) {

        if (!Configuration.itemStages.allowInteractRestricted && !event.getEntityPlayer().isCreative()) {

            final String stage = getEnchantStage(event.getEntityPlayer().getHeldItemMainhand());

            if ((stage != null && !Stages.has(event.getEntityPlayer(), stage))) {

                if (event.getEntityPlayer().world.getTotalWorldTime() % 2 == 0) {

                    sendAttackFailMessage(event.getEntityPlayer(), event.getEntityPlayer().getHeldItemMainhand());
                }
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerInteract (PlayerInteractEvent event) {

        if (event.isCancelable() && !Configuration.itemStages.allowInteractRestricted && !event.getEntityPlayer().isCreative()) {

            final String stage = getStage(event.getItemStack());

            if (stage != null && !Stages.has(event.getEntityPlayer(), stage)) {

                event.setCanceled(true);
            }
        }
    }

    private static final String TRANSLATE_DESCRIPTION = "tooltip.itemstages.description";
    private static final String TRANSLATE_ENCHANT_DESCRIPTION = "tooltip.itemstages.enchant";
    private static final String TRANSLATE_INFO = "tooltip.itemstages.info";
    private static final String TRANSLATE_STAGE = "tooltip.itemstages.stage";
    private static final String TRANSLATE_DROP = "message.itemstages.drop";
    private static final String TRANSLATE_ATTACK = "message.itemstages.attack";

    @SideOnly(Side.CLIENT)
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltip (ItemTooltipEvent event) {

        final EntityPlayerSP player = Minecraft.getMinecraft().player;

        if (player != null) {

            final String itemsStage = getStage(event.getItemStack());
            final String enchantStage = getEnchantStage(event.getItemStack());

            // Add message to items when the player doesn't have access to it.
            if (itemsStage != null && !Stages.has(player, itemsStage) && Configuration.itemStages.changeRestrictionTooltip) {

                event.getToolTip().clear();
                event.getToolTip().add(TextFormatting.WHITE + getUnfamiliarName(event.getItemStack()));
                event.getToolTip().add(" ");
                event.getToolTip().add(TextFormatting.RED + "" + TextFormatting.ITALIC + I18n.format(TRANSLATE_DESCRIPTION));
                event.getToolTip().add(TextFormatting.RED + I18n.format(TRANSLATE_INFO, itemsStage));
            }

            if (enchantStage != null && !Stages.has(player,enchantStage) && Configuration.itemStages.changeRestrictionTooltip) {

                event.getToolTip().add(" ");
                event.getToolTip().add(TextFormatting.RED + "" + TextFormatting.ITALIC + I18n.format(TRANSLATE_ENCHANT_DESCRIPTION));
                event.getToolTip().add(TextFormatting.RED + I18n.format(TRANSLATE_INFO, enchantStage));
            }

            // Adds info about which stage the item is added to. This is more of a debug thing.
            else if (itemsStage != null && (event.getEntityPlayer() != null && event.getEntityPlayer().isCreative() || event.getFlags() == ITooltipFlag.TooltipFlags.ADVANCED)) {

                event.getToolTip().add(TextFormatting.BLUE + I18n.format(TRANSLATE_STAGE) + " " + TextFormatting.WHITE + itemsStage);
            }

            // Removes tooltip info that has been restricted.
            for (final String tipStage : tooltipStages.keySet()) {

                if (!Stages.has(player, tipStage)) {

                    for (final Iterator<String> iterator = event.getToolTip().iterator(); iterator.hasNext();) {

                        final String tooltipLine = iterator.next();

                        for (final String restricted : tooltipStages.get(tipStage)) {

                            if (tooltipLine.startsWith(restricted)) {

                                iterator.remove();
                            }
                        }
                    }
                }
            }
        }
    }

}
