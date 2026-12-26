package com.smd.gctstages.mixin.tconstruct;

import com.smd.gctstages.integration.tconstruct.TinkerStages;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.tools.common.inventory.ContainerToolStation;

@Pseudo
@Mixin(targets = "slimeknights.tconstruct.tools.common.inventory.ContainerToolStation", remap = false)
public abstract class ContainerToolStationMixin {
    @Shadow @Final private EntityPlayer player;

    // A successful preview is still using copies. Throwing here clears the output and shows the station error.
    @Inject(method = "repairTool", at = @At("RETURN"))
    private void gctstages$checkRepair(boolean consume, CallbackInfoReturnable<ItemStack> result) throws TinkerGuiException {
        if (consume || result.getReturnValue().isEmpty()) return;
        ContainerToolStation station = (ContainerToolStation) (Object) this;
        ITextComponent message = TinkerStages.checkStationKits(player, station.getTile());
        if (message != null) throw new TinkerGuiException(message.getUnformattedText());
    }
}
