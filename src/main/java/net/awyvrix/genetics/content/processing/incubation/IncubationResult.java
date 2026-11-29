package net.awyvrix.genetics.content.processing.incubation;

import net.awyvrix.genetics.content.data.custom.GeneValue;

public record IncubationResult(
        GeneValue value,
        double health,
        double stability,
        boolean dead
) {}