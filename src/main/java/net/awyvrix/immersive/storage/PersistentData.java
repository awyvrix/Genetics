package net.awyvrix.immersive.storage;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

public interface PersistentData<T> extends Data<T> {
    ResourceLocation id();
    Codec<T> codec();
    default boolean saveCondition() {
        return true;
    }
}