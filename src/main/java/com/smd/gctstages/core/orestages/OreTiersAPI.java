package com.smd.gctstages.core.orestages;

import com.smd.gctstages.StageRegistry;
import com.smd.gctstages.Stages;

import com.smd.gctstages.GameStages;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.math.NumberUtils;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public final class OreTiersAPI {

    /**
     * A list of all relevant blockstates.
     */
    private static final List<IBlockState> RELEVANT_STATES = new ArrayList<>();

    /**
     * A map which links block states to their stage key.
     */
    public static final Map<IBlockState, Tuple<String, IBlockState>> STATE_MAP = new HashMap<>();

    static {
        StageRegistry.track(() -> STATE_MAP.values().stream().map(Tuple::getFirst)
                .collect(java.util.stream.Collectors.toSet()));
    }

    /**
     * A map of all the replacement state ids.
     */
    public static final Map<String, String> REPLACEMENT_IDS = new HashMap<>();

    public static final List<IBlockState> NON_DEFAULTING = new ArrayList<>();

    public static void addReplacements(String stage, List<IBlockState> originals, List<IBlockState> replacements,
                                       boolean allowDefaultDrop) {
        if (originals.isEmpty()) {
            throw new IllegalArgumentException("No valid blocks to replace!");
        }

        if (replacements.isEmpty()) {
            throw new IllegalArgumentException("No valid blocks to replace with!");
        }

        // Every source receives the same final target. Check the entire batch before changing any rule.
        Set<IBlockState> sources = new LinkedHashSet<>(originals);
        if (!Collections.disjoint(sources, replacements)) {
            throw new IllegalArgumentException("You can not replace a block with itself!");
        }
        IBlockState target = replacements.get(replacements.size() - 1);
        validateTarget(sources, target);
        for (IBlockState original : sources) putReplacement(stage, original, target, allowDefaultDrop);
    }

    private static void validateTarget(Set<IBlockState> sources, IBlockState target) {
        Set<IBlockState> visited = new HashSet<>();
        IBlockState state = target;
        while (true) {
            if (sources.contains(state) || !visited.add(state)) {
                throw new IllegalArgumentException("Cyclic ore replacement through " + state + " targeting " + target);
            }
            Tuple<String, IBlockState> rule = STATE_MAP.get(state);
            if (rule == null) return;
            state = rule.getSecond();
        }
    }

    public static List<IBlockState> getReplacementStates(ItemStack stack) {
        final Block block = Block.getBlockFromItem(stack.getItem());
        // Special case for redstone ore
        if (block == Blocks.REDSTONE_ORE) {
            return Arrays.asList(Blocks.REDSTONE_ORE.getDefaultState(), Blocks.LIT_REDSTONE_ORE.getDefaultState());
        }
        // Special case for wildcard meta
        if (stack.getMetadata() == OreDictionary.WILDCARD_VALUE) {
            return block.getBlockState().getValidStates();
        }
        return Collections.singletonList(getStateFromStack(stack));
    }

    private static IBlockState getStateFromStack(ItemStack stack) {
        final Block block = Block.getBlockFromItem(stack.getItem());
        return block != null ? block.getStateFromMeta(stack.getMetadata()) : Blocks.STONE.getDefaultState();
    }

    public static List<IBlockState> getReplacementStates(String string) {
        final List<IBlockState> states = new ArrayList<>();
        final String[] parts = string.split(":");

        // Only two or 3 arguments is valid.
        if (parts.length < 2 || parts.length > 3) {
            throw new IllegalArgumentException("Invalid block ID. Format is modid:blockid:meta The meta is optional!");
        }

        // Gets block and checks if it is valid
        final Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(parts[0], parts[1]));
        if (block == null) {
            throw new IllegalArgumentException("No block found for " + parts[0] + ":" + parts[1]);
        }

        int meta = 0;

        // Check if meta arg exists
        if (parts.length == 3) {
            // Handles non integer strings
            if (!NumberUtils.isCreatable(parts[2])) {
                // Convert * to the wildcard meta
                if ("*".equalsIgnoreCase(parts[2])) {
                    meta = OreDictionary.WILDCARD_VALUE;
                }
                // Not a valid argument
                else {
                    throw new IllegalArgumentException("Invalid meta for " + string + ". " + parts[2] + " is not a valid meta!");
                }
            }
            // Converts meta string to integer
            else {
                meta = Integer.parseInt(parts[2]);
            }
        }

        // If wildcard, add all valid states.
        if (meta == OreDictionary.WILDCARD_VALUE) {
            states.addAll(block.getBlockState().getValidStates());
        }
        // Add just the requested state.
        else {
            states.add(block.getStateFromMeta(meta));
        }
        return states;
    }

    /**
     * Adds a replacement for a block state.
     *
     * @param stage The stage to add the replacement to.
     * @param original The original block.
     * @param originalMeta The original block meta.
     * @param replacement The replacement block.
     * @param replacementMeta The replacement block meta.
     */
    public static void addReplacement(@Nonnull String stage, @Nonnull Block original, int originalMeta, @Nonnull Block replacement, int replacementMeta, boolean defAllow) {
        addReplacement(stage, original.getStateFromMeta(originalMeta), replacement.getStateFromMeta(replacementMeta), defAllow);
    }

    /**
     * Adds a replacement for a block state.
     *
     * @param stage The stage to add the replacement to.
     * @param original The original block.
     * @param replacement The block to replace it with.
     */
    public static void addReplacement(@Nonnull String stage, @Nonnull Block original, @Nonnull Block replacement, boolean defAllow) {
        addReplacement(stage, original.getDefaultState(), replacement.getDefaultState(), defAllow);
    }

    /**
     * Adds a replacement for a block state.
     *
     * @param stage The stage to add the replacement to.
     * @param original The original block state.
     * @param replacement The state to replace it with.
     */
    public static void addReplacement(@Nonnull String stage, @Nonnull IBlockState original, @Nonnull IBlockState replacement, boolean defAllow) {
        validateTarget(Collections.singleton(original), replacement);
        putReplacement(stage, original, replacement, defAllow);
    }

    private static void putReplacement(String stage, IBlockState original, IBlockState replacement, boolean defAllow) {
        if (hasReplacement(original)) {
            GameStages.LOGGER.info(String.format("Attempted to register duplicate replacement for %s on stage %s. It will be replaced.", original.toString(), stage));
        }

        STATE_MAP.put(original, new Tuple<>(StageRegistry.validate(stage), replacement));

        addRelevantState(original);
        addRelevantState(replacement);

        REPLACEMENT_IDS.put(original.getBlock().getRegistryName().toString(), replacement.getBlock().getRegistryName().toString());

        NON_DEFAULTING.remove(original);
        if (defAllow) NON_DEFAULTING.add(original);
    }

    /**
     * Removes a replacement state.
     *
     * @param state The state to remove.
     */
    public static void removeReplacement(IBlockState state) {
        STATE_MAP.remove(state);
        NON_DEFAULTING.remove(state);
    }

    /**
     * Checks if a state has a replacement for it.
     *
     * @param stage The stage to check.
     * @param state The state to check for.
     * @return Whether or not the state has a replacement.
     */
    public static boolean hasReplacement(@Nonnull IBlockState state) {
        return STATE_MAP.containsKey(state);
    }

    /**
     * Gets a set of all states to be replaced/wrapped.
     *
     * @return A set of all the states to replace/wrap.
     */
    public static Set<IBlockState> getStatesToReplace() {
        return STATE_MAP.keySet();
    }

    /**
     * Gets a list of all the relevant blockstates. This is used internally for getting the
     * list of models to wrap.
     *
     * @return A List of all the relevant states.
     */
    public static List<IBlockState> getRelevantStates() {
        return RELEVANT_STATES;
    }

    /**
     * Gets stage info from a blockstate.
     *
     * @param state The blockstate to get stage info for.
     * @return The stage info for the passed state.
     */
    @Nullable
    public static Tuple<String, IBlockState> getStageInfo(@Nonnull IBlockState state) {
        return STATE_MAP.get(state);
    }

    /** Follow replacements until the player can see the state or no rule remains. */
    public static IBlockState getVisibleState(EntityPlayer player, IBlockState state) {
        Tuple<String, IBlockState> rule = getStageInfo(state);
        while (rule != null && !Stages.has(player, rule.getFirst())) {
            state = rule.getSecond();
            rule = getStageInfo(state);
        }
        return state;
    }

    /**
     * Used internally add a relevant blockstate stage. Just a wrapper to prevent duplicate
     * entries.
     *
     * @param state The blockstate to add.
     */
    private static void addRelevantState(@Nonnull IBlockState state) {
        if (!RELEVANT_STATES.contains(state)) {
            RELEVANT_STATES.add(state);
        }
    }
}
