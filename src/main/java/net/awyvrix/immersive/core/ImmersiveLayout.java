package net.awyvrix.immersive.core;

import net.awyvrix.immersive.elements.SlotElement;
import net.awyvrix.immersive.geometry.HitRegion;
import net.awyvrix.immersive.storage.PersistentData;
import net.awyvrix.immersive.storage.Storage;
import net.awyvrix.immersive.storage.SyncableData;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

public final class ImmersiveLayout {
    public static final Set<HitRegion> hitRegions = new HashSet<>();
    private final Map<ResourceLocation, Element> elements;
    private final Map<ResourceLocation, PersistentData<?>> elementData;
    private final Map<ResourceLocation, SyncableData<?>> syncableData;

    private ImmersiveLayout(Map<ResourceLocation, Element> elements, Map<ResourceLocation, PersistentData<?>> elementData, Map<ResourceLocation, SyncableData<?>> syncableData) {
        this.elements = Map.copyOf(elements);
        this.elementData = elementData;
        this.syncableData = syncableData;
    }

    public Collection<Element> elements() {
        return elements.values();
    }

    public <S> Collection<S> elements(Class<S> c) {
        Collection<S> collection = new ArrayList<>();

        for (Element element : elements.values()) {
            if (c.isInstance(element)) {
                collection.add(c.cast(element));
            }
        }
        return collection;
    }

    public Map<ResourceLocation, SyncableData<?>> syncableData() {
        return syncableData;
    }

    public Element element(ResourceLocation id) {
        return elements.get(id);
    }

    public Collection<PersistentData<?>> elementsData() {
        return elementData.values();
    }

    public Element get(ResourceLocation id) {
        return elements.get(id);
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean isCompletelyEmpty() {
        for (Element element : elements.values()) {
            if (element instanceof SlotElement<?> e) {
                if (!e.storage().isEmpty()) return false;
            }
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    public <T> SlotElement<T> getSlot(ResourceLocation id) {
        if (elements.get(id) instanceof SlotElement<?> e) return (SlotElement<T>) e;
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T> Storage<T> getStorage(ResourceLocation id) {
        if (elements.get(id) instanceof SlotElement<?> e) return (Storage<T>) e.storage();
        return null;
    }

    public <T, S extends Storage<T>> S getStorage(ResourceLocation id, Class<S> c) {
        if (elements.get(id) instanceof SlotElement<?> e) {
            return c.cast(e.storage());
        }
        return null;
    }

    public <T, S extends Storage<T>> Collection<S> getStorages(Class<S> c) {
        Collection<S> collection = new ArrayList<>();

        for (Element element : elements.values()) {
            if (element instanceof SlotElement<?> e) {
                Object rawStorage = e.storage();
                if (c.isInstance(rawStorage)) {
                    collection.add(c.cast(rawStorage));
                }
            }
        }
        return collection;
    }

    public static class Builder {
        private final Map<ResourceLocation, Element> elements = new LinkedHashMap<>();
        private final Map<ResourceLocation, PersistentData<?>> elementData = new LinkedHashMap<>();
        private final Map<ResourceLocation, SyncableData<?>> syncableData = new LinkedHashMap<>();

        public Builder add(Element element) {
            Objects.requireNonNull(element);
            if (elements.putIfAbsent(element.id(), element) != null) throw new IllegalArgumentException("Duplicate element ID: " + element.id());
            if (element instanceof SlotElement<?> slot) {
                if (slot.storage() instanceof PersistentData<?> data &&
                        elementData.putIfAbsent(data.id(), data) != null) throw new IllegalArgumentException("Duplicate data ID: " + data.id());
                if (slot.storage() instanceof SyncableData<?> data &&
                        syncableData.putIfAbsent(data.id(), data) != null) throw new IllegalArgumentException("Duplicate syncableData ID: " + data.id());
            }
            return this;
        }

        public ImmersiveLayout build() {
            return new ImmersiveLayout(elements, elementData, syncableData);
        }
    }
}