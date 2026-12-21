package net.awyvrix.genetics.registry;


import net.awyvrix.genetics.data.custom.GeneType;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class MergeRegistry {
    private boolean initialised;
    private final Map<Set<GeneType>, GeneType> MERGES = new HashMap<>();
    private final Map<GeneType, Set<GeneType>> RECIPES = new HashMap<>();

    public GeneType get(GeneType... genes) {
        return MERGES.get(Set.of(genes));
    }

    public GeneType get(Set<GeneType> key) {
        return MERGES.get(key);
    }

    public Set<GeneType> getRecipes(GeneType key) {
        return RECIPES.get(key);
    }

    public void register(GeneType result, GeneType... ingredients) {
        if (initialised) return;
        MERGES.put(Set.of(ingredients), result);
        RECIPES.put(result, Set.of(ingredients));
    }

    public void remove(GeneType result, GeneType... ingredients) {
        if (initialised) return;
        MERGES.remove(Set.of(ingredients));
        RECIPES.remove(result);
    }

    public void lock() {
        initialised = true;
    }

    public Map<GeneType, Set<GeneType>> map() {
        return RECIPES;
    }
}