package net.awyvrix.virtual;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public class VirtualPartType<T extends VirtualPart> {
    private final ResourceLocation id;
    private final Supplier<T> factory;

    public VirtualPartType(ResourceLocation id, Supplier<T> factory) {
        this.id = id;
        this.factory = factory;
    }

    public T create(Direction side) {
        return factory.get();
    }
}