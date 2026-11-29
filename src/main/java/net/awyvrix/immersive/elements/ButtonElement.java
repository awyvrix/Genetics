package net.awyvrix.immersive.elements;

import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.geometry.HitRegion;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Consumer;

public class ButtonElement implements Element {
    private final ResourceLocation id;
    private HitRegion region;
    private Consumer<InteractionContext> onClick;

    public ButtonElement(ResourceLocation id) {
        this.id = id;
    }

    public ButtonElement region(HitRegion region) {
        this.region = region;
        return this;
    }

    public ButtonElement onClick(Consumer<InteractionContext> action) {
        this.onClick = Objects.requireNonNull(action);
        return this;
    }

    public ResourceLocation id() {
        return id;
    }

    public HitRegion region() {
        return region;
    }

    public Consumer<InteractionContext> onClick() {
        return onClick;
    }
}