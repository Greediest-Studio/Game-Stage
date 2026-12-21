package com.smd.gamestages.integration.jei.itemstages;

import com.smd.gamestages.StageRegistry;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;

public final class RecipeCategoryStages {

    static final ListMultimap<String, String> BY_STAGE = ArrayListMultimap.create();

    private RecipeCategoryStages() {
    }

    public static void add(String stage, String categoryId) {
        BY_STAGE.put(StageRegistry.register(stage), categoryId);
    }
}
