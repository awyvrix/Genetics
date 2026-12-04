package net.awyvrix.immersive.elements;

import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.HittableElement;
import net.awyvrix.immersive.core.InteractionContext;
import net.awyvrix.immersive.core.RenderableElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.renderer.data.HoverContext;
import net.awyvrix.immersive.renderer.data.HoverResult;
import net.awyvrix.immersive.renderer.data.RenderContext;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public class ButtonElement implements Element, RenderableElement, HittableElement {
    private final ResourceLocation id;
    private HitRegion region;
    private Consumer<InteractionContext> onClick;
    private Function<HoverContext, HoverResult> hoverInfo;
    private Consumer<RenderContext> render;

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

    public ButtonElement hoverInfo(Function<HoverContext, HoverResult> provider) {
        this.hoverInfo = provider;
        return this;
    }

    public ButtonElement render(Consumer<RenderContext> render) {
        this.render = render;
        return this;
    }

    public ResourceLocation id() {
        return id;
    }

    @Override
    public HitRegion region() {
        return region;
    }

    public Consumer<InteractionContext> onClick() {
        return onClick;
    }

    @Override
    public Function<HoverContext, HoverResult> hoverInfo() {
        return hoverInfo;
    }

    @Override
    public Consumer<RenderContext> renderInfo() {
        return render;
    }
}