package com.smd.gamestages.core.effectstages;

import java.util.Collections;

import com.smd.gamestages.StageRegistry;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EffectStagesTest {
    @Test
    void onlyRestrictedEffectsRequireTheMatchingStage() {
        ResourceLocation effect = new ResourceLocation("example", "haste");
        EffectStages.addEffectStage("Alchemy", effect);
        assertEquals("alchemy", EffectStages.getStage(effect));
        assertTrue(StageRegistry.getStages().contains("alchemy"));
        assertFalse(EffectStages.allows(effect, Collections.emptySet()));
        assertFalse(EffectStages.allows(effect, Collections.singleton("other")));
        assertTrue(EffectStages.allows(effect, Collections.singleton("alchemy")));
        assertTrue(EffectStages.allows(new ResourceLocation("minecraft", "haste"), Collections.emptySet()));
        assertThrows(IllegalArgumentException.class, () -> EffectStages.addEffectStage(" ", effect));
        assertEquals("alchemy", EffectStages.getStage(effect));
    }

    @Test
    void replacementDropsOnlyTheLastImplicitReference() {
        ResourceLocation a = new ResourceLocation("example", "first");
        ResourceLocation b = new ResourceLocation("example", "second");
        EffectStages.addEffectStage("temporary_effect", a);
        EffectStages.addEffectStage("temporary_effect", b);
        EffectStages.addEffectStage("replacement", a);
        assertTrue(StageRegistry.getStages().contains("temporary_effect"));
        EffectStages.addEffectStage("replacement", b);
        assertFalse(StageRegistry.getStages().contains("temporary_effect"));
        StageRegistry.register("replacement");
        EffectStages.addEffectStage("final_effect", a);
        EffectStages.addEffectStage("final_effect", b);
        assertTrue(StageRegistry.getStages().contains("replacement"));
    }
}
