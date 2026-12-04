package net.awyvrix.immersive.management;

import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.storage.PersistentData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

import static net.awyvrix.genetics.Genetics.LOGGER;

public final class PersistenceManager {
    public static void save(ImmersiveLayout layout, CompoundTag tag) {
        for (PersistentData<?> element : layout.elementsData()) {
            if (element.saveCondition()) saveData(element, tag);
        }
    }

    public static void load(ImmersiveLayout layout, CompoundTag tag) {
        for (PersistentData<?> element : layout.elementsData()) {
            loadData(element, tag);
        }
    }

    private static <T> void saveData(PersistentData<T> data, CompoundTag tag) {
        data.codec().encodeStart(NbtOps.INSTANCE, data.get())
                .resultOrPartial(LOGGER::error)
                .ifPresent(nbt -> tag.put(data.id().toString(), nbt));
    }

    private static <T> void loadData(PersistentData<T> data, CompoundTag tag) {
        String key = data.id().toString();

        if (!tag.contains(key)) return;
        data.codec().parse(NbtOps.INSTANCE, tag.get(key))
                .resultOrPartial(LOGGER::error)
                .ifPresent(data::set);
    }
}