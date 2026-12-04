package net.awyvrix.immersive.elements;

import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.core.HittableElement;
import net.awyvrix.immersive.core.RenderableElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.renderer.data.HoverContext;
import net.awyvrix.immersive.renderer.data.HoverResult;
import net.awyvrix.immersive.renderer.data.RenderContext;
import net.awyvrix.immersive.storage.Storage;
import net.awyvrix.immersive.storage.TransferHandler;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;
import java.util.function.Function;

public class SlotElement<T> implements Element, RenderableElement, HittableElement {
    private final ResourceLocation id;
    private HitRegion region;
    private Storage<T> storage;
    private TransferHandler<T> handler;
    private Function<HoverContext, HoverResult> hoverInfo;
    private Consumer<RenderContext> render;

    public SlotElement(ResourceLocation id) {
        this.id = id;
    }

    public SlotElement<T> region(HitRegion region) {
        this.region = region;
        return this;
    }

    public SlotElement<T> storage(Storage<T> storage) {
        this.storage = storage;
        return this;
    }

    public SlotElement<T> handler(TransferHandler<T> handler) {
        this.handler = handler;
        return this;
    }

    public SlotElement<T> hoverInfo(Function<HoverContext, HoverResult> provider) {
        this.hoverInfo = provider;
        return this;
    }

    public SlotElement<T> render(Consumer<RenderContext> render) {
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

    public Storage<T> storage() {
        return storage;
    }

    public TransferHandler<T> handler() {
        return handler;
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