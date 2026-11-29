package net.awyvrix.immersive.elements;

import net.awyvrix.immersive.core.Element;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.storage.Storage;
import net.awyvrix.immersive.storage.TransferHandler;
import net.minecraft.resources.ResourceLocation;

public class SlotElement<T> implements Element {
    private final ResourceLocation id;
    private HitRegion region;
    private Storage<T> storage;
    private TransferHandler<T> handler;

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

    public ResourceLocation id() {
        return id;
    }

    public HitRegion region() {
        return region;
    }

    public Storage<T> storage() {
        return storage;
    }

    public TransferHandler<T> handler() {
        return handler;
    }
}