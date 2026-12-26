package com.smd.gctstages.integration.tconstruct;

import com.smd.gctstages.Stages;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import slimeknights.tconstruct.library.events.TinkerCraftingEvent;
import slimeknights.tconstruct.library.materials.Material;

final class TinkerRequirements {
    private final Set<String> owned;
    private final List<ITextComponent> missing = new ArrayList<>();

    TinkerRequirements(Set<String> owned) {
        this.owned = owned;
    }

    void checkKit(String material) {
        require(TinkerStageRules.TOOL_MATERIAL_STAGES.get(material), "gctstages.tinker.kit",
                () -> new TextComponentTranslation(String.format(Material.LOC_Name, material)));
    }

    void require(Collection<String> stages, String key) {
        require(stages, key, null);
    }

    void require(Collection<String> stages, String key, @Nullable Supplier<?> name) {
        if (stages.isEmpty() || Stages.any(owned, stages)) return;

        ITextComponent action = name == null ? new TextComponentTranslation(key) : new TextComponentTranslation(key, name.get());
        String requirement = stages.size() == 1 ? "gctstages.tinker.required" : "gctstages.tinker.required_any";
        ITextComponent line = new TextComponentTranslation(requirement, action, String.join(", ", new TreeSet<>(stages)));
        if (!missing.contains(line)) missing.add(line);
    }

    @Nullable
    ITextComponent message() {
        ITextComponent result = null;
        for (ITextComponent line : missing) {
            if (result == null) result = line.createCopy();
            else result.appendText("\n").appendSibling(line.createCopy());
        }
        return result;
    }

    void cancelIfMissing(TinkerCraftingEvent event) {
        ITextComponent message = message();
        if (message != null) event.setCanceled(message.getUnformattedText());
    }
}
