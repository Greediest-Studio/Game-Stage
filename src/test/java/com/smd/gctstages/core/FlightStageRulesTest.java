package com.smd.gctstages.core;

import com.smd.gctstages.config.Configuration.FlightConfig;
import com.smd.gctstages.config.Configuration.FlightMode;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FlightStageRulesTest {
    @Test void combinesRequirements() {
        FlightConfig config = new FlightConfig();
        assertFalse(new FlightStageRules(config).active);
        config.needGameStages = " Fly, basic ";
        config.list = new String[] {"nether:[-1, 7]", "extra:[-1]"};
        FlightStageRules rules = new FlightStageRules(config);
        Set<String> owned = new HashSet<>(Arrays.asList("fly", "basic"));
        assertTrue(rules.allows(0, owned));
        assertFalse(rules.allows(7, owned));
        owned.add("nether");
        assertTrue(rules.allows(7, owned));
        assertFalse(rules.allows(-1, owned));
        owned.add("extra");
        assertTrue(rules.allows(-1, owned));
        owned.remove("basic");
        assertFalse(rules.allows(-1, owned));
    }

    @Test void dimensionRestrictions() {
        FlightConfig config = new FlightConfig();
        config.dimensionIdList = new int[]{7};
        config.mode = FlightMode.ALLOW_LIST;
        assertFalse(new FlightStageRules(config).allows(0, Collections.emptySet()));
        config.mode = FlightMode.DENY_LIST;
        assertFalse(new FlightStageRules(config).allows(7, Collections.emptySet()));
        config.mode = FlightMode.ALWAYS_DENY;
        assertFalse(new FlightStageRules(config).allows(0, Collections.emptySet()));
        config.enabled = false;
        assertTrue(new FlightStageRules(config).allows(0, Collections.emptySet()));
    }
}
