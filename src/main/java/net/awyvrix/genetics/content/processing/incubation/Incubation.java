package net.awyvrix.genetics.content.processing.incubation;

import net.awyvrix.genetics.data.custom.GeneValue;

import javax.annotation.Nullable;

public interface Incubation {
    @Nullable
    GeneValue tick(IncubationConditions conditions);

    default double progress() {
        return 0;
    }

    default double health() {
        return 0;
    }

    default double purity() {
        return 0;
    }

    default double stability() {
        return 0;
    }

    default String alleleFirst() {
        return "";
    }

    default double alleleFirstValue() {
        return 0;
    }

    default String alleleSecond() {
        return "";
    }

    default double alleleSecondValue() {
        return 0;
    }
}
