package com.smd.gamestages.item;

import com.smd.gamestages.Tags;
import com.smd.gamestages.config.Configuration;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.oredict.ShapedOreRecipe;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.smd.gamestages.item.LockedItemHandler.isUnlocked;


@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class ItemPouchOfUnknown extends Item {

    private static final ResourceLocation POUCH_ID = new ResourceLocation("pouchofunknown", "pouch");
    private static ItemPouchOfUnknown registeredPouch;
    private static Supplier<ItemPouchOfUnknown> pouchFactory = ItemPouchOfUnknown::new;
    private static Function<EntityPlayer, ItemStack> equippedPouchLookup = player -> ItemStack.EMPTY;

    public static final String INVENTORY_TAG_NAME = "Inventory";

    protected ItemPouchOfUnknown() {
        this.setTranslationKey("gamestages.pouch");
        this.setRegistryName(POUCH_ID);
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.MISC);
    }

    public static void registerEquipmentIntegration(Supplier<ItemPouchOfUnknown> factory,
                                                    Function<EntityPlayer, ItemStack> lookup) {
        pouchFactory = factory;
        equippedPouchLookup = lookup;
    }

    @SubscribeEvent
    public static void registerItem(RegistryEvent.Register<Item> event) {
        if (!Configuration.pouchOfUnknown.enabled) {
            return;
        }

        registeredPouch = pouchFactory.get();
        event.getRegistry().register(registeredPouch);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void registerRecipe(RegistryEvent.Register<IRecipe> event) {
        if (registeredPouch != null) {
            event.getRegistry().register(new ShapedOreRecipe(null, registeredPouch,
                    "   ", "LGL", " L ", 'L', "leather", 'G', "ingotGold").setRegistryName(POUCH_ID));
        }
    }

    public static boolean isUsableBy(EntityPlayer player, ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == registeredPouch && isUnlocked(player, stack);
    }

    static ItemStack findEquippedPouch(EntityPlayer player) {
        return equippedPouchLookup.apply(player);
    }

    static boolean isRegistered() {
        return registeredPouch != null;
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onModelReg(ModelRegistryEvent event) {
        if (registeredPouch != null) {
            ModelLoader.setCustomModelResourceLocation(registeredPouch, 0, new ModelResourceLocation(POUCH_ID, "inventory"));
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (player != null) {
            int canPickupItemCount = 0;
            int totalItemCount = 0;
            List<ItemStack> items = PouchInventory.getItems(stack);
            for (ItemStack newStack : items) {
                if (!newStack.isEmpty() && isUnlocked(player, newStack)) {
                    canPickupItemCount++;
                }
                if (!newStack.isEmpty()) {
                    totalItemCount++;
                }
            }
            String pickupItemDisplay = TextFormatting.GREEN + I18n.format("pouchofunknown.tooltip.pickupable", String.valueOf(canPickupItemCount));
            String totalItemDisplay = TextFormatting.YELLOW + I18n.format("pouchofunknown.tooltip.total", String.valueOf(totalItemCount));
            tooltip.add(pickupItemDisplay);
            tooltip.add(totalItemDisplay);
            tooltip.add(TextFormatting.GRAY + I18n.format("pouchofunknown.tooltip.maxcapacity", String.valueOf(Configuration.pouchOfUnknown.pouchCapacity)));
        }
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        if (playerIn instanceof EntityPlayerMP && !worldIn.isRemote) {
            EntityPlayerMP player = (EntityPlayerMP) playerIn;
            ItemStack pouch = playerIn.getHeldItem(handIn);
            boolean pickUpAll = player.isSneaking();
            int dropCount = 0;
            List<ItemStack> items = PouchInventory.getItems(pouch);
            boolean isInventoryFull = false;
            boolean hasEmptySlot = pickUpAll || player.inventory.getFirstEmptyStack() >= 0;
            for (int i = items.size() - 1; i >= 0; i--) {
                ItemStack current = items.get(i);
                if (isUnlocked(player, current)) {
                    if (!current.isEmpty() && hasEmptySlot) {
                        dropCount++;
                        items.set(i, ItemStack.EMPTY);
                        ItemHandlerHelper.giveItemToPlayer(player, current);
                        hasEmptySlot = pickUpAll || player.inventory.getFirstEmptyStack() >= 0;
                    }
                    if (!pickUpAll && !hasEmptySlot) {
                        isInventoryFull = true;
                    }
                }
            }
            PouchInventory.setItems(pouch, items);
            if (dropCount == 0) {
                if (isInventoryFull) {
                    player.sendMessage(new TextComponentTranslation("pouchofunknown.open_message_full_inventory").setStyle(new Style().setColor(TextFormatting.RED)));
                } else {
                    player.sendMessage(new TextComponentTranslation("pouchofunknown.open_message_empty").setStyle(new Style().setColor(TextFormatting.RED)));
                }
            } else {
                player.sendMessage(new TextComponentTranslation("pouchofunknown.open_message", String.valueOf(dropCount)).setStyle(new Style().setColor(TextFormatting.GREEN)));
            }
            player.sendContainerToPlayer(player.inventoryContainer);
        }
        return ActionResult.newResult(EnumActionResult.SUCCESS, playerIn.getHeldItem(handIn));
    }

    @Override
    public EnumRarity getForgeRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}
