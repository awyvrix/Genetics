package net.awyvrix.genetics.client.particles;

import net.awyvrix.genetics.Genetics;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, Genetics.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CHAMBER_BUBBLE =
            PARTICLE_TYPES.register("chamber_bubble", () -> new SimpleParticleType(false));

    public static void register(IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }
}