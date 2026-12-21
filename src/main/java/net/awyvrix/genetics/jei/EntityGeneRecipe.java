package net.awyvrix.genetics.jei;

import net.awyvrix.genetics.data.custom.GeneType;
import net.minecraft.world.entity.EntityType;

import java.util.List;

public record EntityGeneRecipe(EntityType<?> entityType, List<GeneType> genes) {}