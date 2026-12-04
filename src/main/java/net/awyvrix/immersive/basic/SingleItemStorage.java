package net.awyvrix.immersive.basic;

import com.mojang.serialization.Codec;
import net.awyvrix.immersive.storage.PersistentData;
import net.awyvrix.immersive.storage.Storage;
import net.awyvrix.immersive.storage.SyncableData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SingleItemStorage implements Storage<ItemStack>, PersistentData<ItemStack>, SyncableData<ItemStack> {
    private final ResourceLocation id;
    private final Item validItem;
    private ItemStack stack = ItemStack.EMPTY;
    private boolean isDirty = false;

    public SingleItemStorage(ResourceLocation id, Item validItem) {
        this.id = id;
        this.validItem = validItem;
    }

    @Override
    public ResourceLocation id() {
        return id;
    }

    @Override
    public ItemStack get() {
        return stack.copy();
    }

    @Override
    public void set(ItemStack value) {
        if (!value.isEmpty() && value.getItem() != validItem) throw new IllegalArgumentException("Invalid item");
        stack = value.copy();
        isDirty = true;
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public void clear() {
        set(ItemStack.EMPTY);
    }

    @Override
    public boolean canInsertCheck(ItemStack stack) {
        return stack.getItem().equals(validItem);
    }

    @Override
    public boolean saveCondition() {
        return !stack.isEmpty();
    }

    @Override
    public Codec<ItemStack> codec() {
        return ItemStack.CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ItemStack> streamCodec() {
        return ItemStack.OPTIONAL_STREAM_CODEC;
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
    public void applySync(ItemStack value) {
        this.stack = value.copy();
        this.isDirty = false;
    }

    public Item validItem() {
        return validItem;
    }
}