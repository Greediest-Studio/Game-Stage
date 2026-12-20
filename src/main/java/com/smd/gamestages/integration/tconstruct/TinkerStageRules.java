package com.smd.gamestages.integration.tconstruct;

import java.util.HashSet;
import java.util.Set;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

final class TinkerStageRules {

    static final Set<String> GENERAL_CRAFTING_STAGES = new HashSet<>();
    static final Set<String> GENERAL_PART_REPLACING_STAGES = new HashSet<>();
    static final Set<String> GENERAL_PART_BUILDING_STAGES = new HashSet<>();
    static final Set<String> GENERAL_MODIFIER_STAGES = new HashSet<>();
    static final Multimap<String, String> TOOL_CRAFTING_STAGES = HashMultimap.create();
    static final Multimap<String, String> TOOL_MATERIAL_STAGES = HashMultimap.create();
    static final Multimap<String, String> TOOL_MODIFIER_STAGES = HashMultimap.create();

    private TinkerStageRules () {
    }
}
