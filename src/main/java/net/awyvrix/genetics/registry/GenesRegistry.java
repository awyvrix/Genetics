package net.awyvrix.genetics.registry;

import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.genetics.Gene;
import net.neoforged.bus.api.Event;

import java.util.*;

public final class GenesRegistry {
    boolean initialised;
    private final Map<Class<? extends Event>, LinkedHashSet<Gene>> registry = new HashMap<>();
    private final List<Class<? extends Event>> events = new ArrayList<>();
    private final Map<GeneType, Gene> genes = new HashMap<>();
    private final Map<Gene, GeneType> revGenes = new HashMap<>();

    @SafeVarargs
    public final void register(GeneType type, Gene gene, Class<? extends Event>... ev) {
        if (initialised) return;
        for (Class<? extends Event> event : ev) {
            registry.computeIfAbsent(event, e -> new LinkedHashSet<>()).add(gene);
            genes.put(type, gene);
            revGenes.put(gene, type);
            validate(type);

            if (!events.contains(event)) events.add(event);
        }
        if (ev.length == 0) {
            genes.put(type, gene);
            revGenes.put(gene, type);
        }
    }

    private void validate(GeneType type) {
        Gene gene = genes.get(type);
        IncubationConditions conditions = gene.incubationConditions();
        int value = 0;

        for (String alleleType : gene.alleles().keySet()) {
            value += gene.alleles().get(alleleType);
        }

        if (value != 100) throwException(gene, "Summary of allowedAlleles() must equals to 100; Current: " + value);
        validateConditions(conditions, gene);
    }

    public void removeGene(List<GeneType> types) {
        if (initialised) return;
        for (GeneType type : types) {
            removeGene(type);
        }
    }

    public void removeGene(GeneType gene) {
        if (initialised) return;
        this.genes.remove(gene);
    }

    public List<Class<? extends Event>> events() {
        return events;
    }

    public Map<Class<? extends Event>, LinkedHashSet<Gene>> registry() {
        return registry;
    }

    public Gene get(GeneType type) {
        return genes.get(type);
    }

    public GeneType get(Gene gene) {
        return revGenes.get(gene);
    }

    private void throwException(Gene gene, String message) {
        throw new IllegalArgumentException("Cannot register " + gene + "\n  " + message);
    }

    private void validateConditions(IncubationConditions conditions, Gene gene) {
        if (conditions.temp() < -10 || conditions.temp() > 10) throwException(gene, "Incubation Conditions must be in bounds [-10; 10]; Current: Temperature " + conditions.temp());
        if (conditions.ph() < 0 || conditions.ph() > 10) throwException(gene, "Incubation Conditions must be in bounds [-10; 10]; Current: Ph " + conditions.ph());
        if (conditions.hv() < 0 || conditions.hv() > 10) throwException(gene, "Incubation Conditions must be in bounds [-10; 10]; Current: Hv " + conditions.hv());

        if (conditions.temp() % 1 != 0) throwException(gene, "Incubation Conditions must be whole number; Current: Temperature " + conditions.temp());
        if (conditions.ph() % 1 != 0) throwException(gene, "Incubation Conditions must be whole number; Current: Ph " + conditions.ph());
        if (conditions.hv() % 1 != 0) throwException(gene, "Incubation Conditions must be whole number; Current: Hv " + conditions.hv());
    }

    public Collection<Gene> keySet() {
        return genes.values();
    }

    public void lock() {
        initialised = true;
    }
}