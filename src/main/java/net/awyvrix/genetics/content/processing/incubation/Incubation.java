package net.awyvrix.genetics.content.processing.incubation;

import net.awyvrix.genetics.content.data.custom.GeneValue;

import javax.annotation.Nullable;

public interface Incubation {
    @Nullable
    GeneValue tick(IncubationConditions conditions);
}
