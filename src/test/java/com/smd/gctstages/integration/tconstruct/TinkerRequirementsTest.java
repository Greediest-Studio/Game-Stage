package com.smd.gctstages.integration.tconstruct;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.text.translation.LanguageMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TinkerRequirementsTest {
    @Test void skipsUnrestrictedAndSatisfiedRules() {
        TinkerRequirements requirements = new TinkerRequirements(Collections.singleton("bronze"));
        requirements.checkKit("wood");
        requirements.require(Arrays.asList("iron", "bronze"), "gctstages.tinker.craft");
        assertNull(requirements.message());
    }

    @Test void reportsMissingGroupsAndKitAlternativesInBothLanguages() throws IOException {
        Map<String, String> previous = new HashMap<>(LanguageMap.instance.languageList);
        TinkerStageRules.TOOL_MATERIAL_STAGES.putAll("manyullyn", Arrays.asList("nether", "alloys"));
        try {
            TinkerRequirements requirements = new TinkerRequirements(Collections.singleton("basic"));
            requirements.require(Collections.singleton("basic"), "gctstages.tinker.craft");
            requirements.require(Collections.singleton("smithing"), "gctstages.tinker.modify");
            requirements.checkKit("manyullyn");
            requirements.checkKit("manyullyn");
            loadLanguage("en_us");
            assertEquals("Modifying tools requires stage smithing.\n"
                    + "Using a Manyullyn sharpening kit requires any one of these stages: alloys, nether.",
                    requirements.message().getUnformattedText());
            loadLanguage("zh_cn");
            assertEquals("强化工具需要解锁阶段「smithing」。\n使用玛玉灵磨制工具需要解锁以下任一阶段：alloys, nether。",
                    requirements.message().getUnformattedText());

            TinkerRequirements unlocked = new TinkerRequirements(Collections.singleton("nether"));
            unlocked.checkKit("manyullyn");
            assertNull(unlocked.message());
        } finally {
            TinkerStageRules.TOOL_MATERIAL_STAGES.removeAll("manyullyn");
            LanguageMap.replaceWith(previous);
        }
    }

    private static void loadLanguage(String locale) throws IOException {
        for (String mod : Arrays.asList("gctstages", "tconstruct")) {
            try (InputStream stream = TinkerRequirementsTest.class.getResourceAsStream(
                    "/assets/" + mod + "/lang/" + locale + ".lang")) {
                assertNotNull(stream);
                LanguageMap.inject(stream);
            }
        }
    }
}
