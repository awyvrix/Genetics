package net.awyvrix.immersive.storage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public interface SyncableData<T> extends Data<T> {
    ResourceLocation id();
    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();
    boolean isDirty();
    void clearDirty();
    void applySync(T value);
}