package net.awyvrix.genetics.util;

import net.awyvrix.genetics.Genetics;
import net.minecraft.resources.ResourceLocation;

public class ImmersiveUtil {
    public static ResourceLocation getId(String id) {
        return ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, id);
    }
}
