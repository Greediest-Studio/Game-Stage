package com.smd.gamestages.integration.crafttweaker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScriptActionTest {

    @Test
    void descriptionAndOperationRunOnlyWhenRequested() {
        List<String> calls = new ArrayList<>();
        ScriptAction action = new ScriptAction(() -> {
            calls.add("describe");
            return "Set a stage";
        }, () -> calls.add("apply"));

        assertTrue(calls.isEmpty());
        action.apply();
        assertEquals(Collections.singletonList("apply"), calls);
        assertEquals("Set a stage", action.describe());
        assertEquals(Arrays.asList("apply", "describe"), calls);
    }

    @Test
    void preservesOperationErrorsForCraftTweaker() {
        IllegalArgumentException error = new IllegalArgumentException("Missing stage");
        ScriptAction action = new ScriptAction(() -> "Set a stage", () -> {
            throw error;
        });

        assertSame(error, assertThrows(IllegalArgumentException.class, action::apply));
    }
}
