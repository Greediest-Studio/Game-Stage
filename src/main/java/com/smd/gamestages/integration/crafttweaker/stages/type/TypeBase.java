package com.smd.gamestages.integration.crafttweaker.stages.type;

public abstract class TypeBase<T> {
    protected final T value;

    protected TypeBase(T value) {
        this.value = value;
    }

    /**
     * Get the value of the input Type.
     */
    public T getValue() {
        return value;
    }

    /**
     * Checks if the value passed is "staged" or set to the Class value.
     */
    public boolean isStaged(T toCompare) {
        return value.equals(toCompare);
    }

    /**
     * Build method which each Type will implement to tell the Staging Mods what to do.
     */
    public void build(String stageName) {
    }
}
