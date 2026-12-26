package com.smd.gctstages.mixin.tconstruct;

import com.smd.gctstages.integration.tconstruct.TinkerStages;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import slimeknights.tconstruct.tools.common.inventory.ContainerToolStation;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.tools.common.inventory.SlotToolStationOut", remap = false)
public abstract class SlotToolStationOutMixin extends Slot {
    @Shadow public ContainerToolStation parent;

    private SlotToolStationOutMixin(IInventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    // Tinkers copies the output to every viewer, whose stages may differ from the crafter's.
    @Override
    public boolean canTakeStack(EntityPlayer player) {
        if (!super.canTakeStack(player)) return false;
        if (!getHasStack()) return true;
        ITextComponent message = TinkerStages.checkStationKits(player, parent.getTile());
        if (message == null) return true;
        if (!player.world.isRemote) player.sendStatusMessage(message, true);
        return false;
    }
}
