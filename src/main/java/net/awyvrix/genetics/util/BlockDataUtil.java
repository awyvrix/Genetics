package net.awyvrix.genetics.util;

import net.awyvrix.genetics.data.samples.BloodSample;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.HashMap;
import java.util.Map;

public final class BlockDataUtil {

    public static Map<String, BloodSample> getSamples(ItemStack stack, HolderLookup.Provider registries) {
        CustomData beData = stack.get(DataComponents.BLOCK_ENTITY_DATA);

        if (beData == null) return Map.of();
        CompoundTag tag = beData.getUnsafe();
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        Map<String, BloodSample> result = new HashMap<>();

        for (String key : tag.getAllKeys()) {
            if (key.startsWith("genetics:blood_sample")) {
                BloodSample.CODEC.parse(ops, tag.get(key))
                        .result()
                        .ifPresent(sample -> result.put(key, sample));
            }
        }
        return result;
    }

    public static Map<String, ItemStack> getItems(ItemStack stack, HolderLookup.Provider registries) {
        CustomData beData = stack.get(DataComponents.BLOCK_ENTITY_DATA);

        if (beData == null) return Map.of();
        CompoundTag tag = beData.getUnsafe();
        Map<String, ItemStack> result = new HashMap<>();

        for (String key : tag.getAllKeys()) {
            if (key.equals("x") || key.equals("y") || key.equals("z") || key.equals("id") || key.startsWith("genetics:blood_sample")) continue;
            if (tag.contains(key, Tag.TAG_COMPOUND)) {
                ItemStack parsedStack = ItemStack.parseOptional(registries, tag.getCompound(key));

                if (!parsedStack.isEmpty()) result.put(key, parsedStack);
            }
        }
        return result;
    }
}