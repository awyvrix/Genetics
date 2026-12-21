package net.awyvrix.genetics.jei;

import net.awyvrix.genetics.data.custom.GeneType;

import java.util.List;

public record GeneSynthesisRecipe(List<GeneType> inputs, GeneType output) {}