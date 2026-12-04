package net.awyvrix.virtual;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public interface VirtualPart {
    ResourceLocation id();

    Direction side();

    void onAdded();
    void onRemoved();

    void tick();

    void writeNbt(CompoundTag tag);
    void readNbt(CompoundTag tag);
}