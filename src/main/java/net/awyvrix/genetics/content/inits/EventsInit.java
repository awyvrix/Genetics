package net.awyvrix.genetics.content.inits;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.awyvrix.genetics.registry.GenesRegistry;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;

import java.util.LinkedHashSet;

public final class EventsInit {
    public static void register(IEventBus bus) {
        for (Class<? extends Event> event : Genetics.genesRegistry.events()) {
            register(bus, event);
        }
    }

    private static <T extends Event> void register(IEventBus bus, Class<T> event) {
        bus.addListener(event, EventsInit::dispatch);
    }

    private static void dispatch(Event event) {
        GenesRegistry registry = Genetics.genesRegistry;
        LinkedHashSet<Gene> genes = registry.registry().get(event.getClass());

        if (genes == null) return;
        for (Gene gene : genes) {
            gene.event(event);
        }
    }
}