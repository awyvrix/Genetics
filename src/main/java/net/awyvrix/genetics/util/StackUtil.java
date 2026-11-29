package net.awyvrix.genetics.util;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public class StackUtil {
    public static boolean isValid(ItemStack stack, Item item, Supplier<? extends DataComponentType<?>> type) {
        return stack.is(item) && stack.has(type);
    }
}
