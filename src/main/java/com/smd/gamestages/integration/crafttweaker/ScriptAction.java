package com.smd.gamestages.integration.crafttweaker;

import java.util.function.Supplier;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;

public final class ScriptAction implements IAction {

    private final Supplier<String> description;
    private final Runnable operation;

    ScriptAction(Supplier<String> description, Runnable operation) {
        this.description = description;
        this.operation = operation;
    }

    public static void apply(String description, Runnable operation) {
        apply(() -> description, operation);
    }

    public static void apply(Supplier<String> description, Runnable operation) {
        CraftTweakerAPI.apply(new ScriptAction(description, operation));
    }

    @Override
    public void apply() {
        operation.run();
    }

    @Override
    public String describe() {
        return description.get();
    }
}
