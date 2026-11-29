package net.awyvrix.immersive;

import com.mojang.serialization.Codec;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.immersive.storage.PersistentData;
import net.awyvrix.immersive.storage.Storage;
import net.awyvrix.immersive.storage.SyncableData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public class BloodSampleStorage implements Storage<BloodSample>, PersistentData<BloodSample>, SyncableData<BloodSample> {
    private final ResourceLocation id;
    private BloodSample sample = BloodSample.DEFAULT();
    private boolean isDirty = false;

    public BloodSampleStorage(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation id() {
        return id;
    }

    @Override
    public BloodSample get() {
        return sample;
    }

    @Override
    public void set(BloodSample sample) {
        if (sample == null) clear();
        isDirty = true;
        this.sample = sample;
    }

    @Override
    public boolean isEmpty() {
        return sample.isEmpty();
    }

    @Override
    public void clear() {
        set(BloodSample.DEFAULT());
    }

    @Override
    public boolean canInsertCheck(BloodSample sample) {
        return !sample.isEmpty();
    }

    @Override
    public boolean saveCondition() {
        return !sample.isEmpty();
    }

    @Override
    public Codec<BloodSample> codec() {
        return BloodSample.CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, BloodSample> streamCodec() {
        return BloodSample.STREAM_CODEC;
    }

    @Override
    public boolean isDirty() {
        return isDirty;
    }

    @Override
    public void clearDirty() {
        isDirty = false;
    }

    @Override
    public void applySync(BloodSample value) {
        this.sample = value.copy();
        this.isDirty = false;
    }
}
