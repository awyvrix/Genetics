package net.awyvrix.genetics.content.events;

import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.registry.GenesRegistry;
import net.awyvrix.genetics.registry.MergeRegistry;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

import java.util.List;

public class GenesRegistryModifyEvent extends Event implements IModBusEvent {
    private final GenesRegistry genesRegistry;
    private final MergeRegistry mergeRegistry;

    public GenesRegistryModifyEvent(GenesRegistry registry, MergeRegistry mergeRegistry) {
        this.genesRegistry = registry;
        this.mergeRegistry = mergeRegistry;
    }

    public void removeGeneType(GeneType type) {
        genesRegistry.removeGene(type);
    }

    public void removeGeneType(List<GeneType> types) {
        genesRegistry.removeGene(types);
    }

    public void removeRecipe(GeneType result, GeneType... ingredients) {
        mergeRegistry.remove(result, ingredients);
    }
}
