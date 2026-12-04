package net.awyvrix.immersive.basic;

import net.awyvrix.immersive.elements.ButtonElement;
import net.awyvrix.immersive.elements.SlotElement;
import net.minecraft.resources.ResourceLocation;

public class Elements {
    public static ButtonElement button(ResourceLocation id) {
        return new ButtonElement(id);
    }

    public static <T> SlotElement<T> slot(ResourceLocation id) {
        return new SlotElement<>(id);
    }
}