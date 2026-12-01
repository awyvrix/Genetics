package net.awyvrix.genetics.content.data;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.genetics.content.inits.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

public final class GeneticsItemProperties {
    public static void addCustomItemProperties() {
        ItemProperties.register(
                ModItems.SYRINGE.get(),
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "filled"),
                (stack, level, entity, seed) -> {
                    BloodSample sample = stack.get(ModDataComponents.BLOOD_SAMPLE);
                    return (sample == null || sample.isEmpty()) ? 0.0f : 1.0f;
                }
        );

        ItemProperties.register(
                ModItems.SYRINGE.get(),
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "freeze"),
                (stack, level, entity, seed) -> {
                    BloodSample sample = stack.get(ModDataComponents.BLOOD_SAMPLE);

                    if (sample == null) return 0.0f;
                    int freeze = (level != null)
                            ? sample.update(level.getGameTime()).freezeTime()
                            : sample.freezeTime();

                    return Math.clamp(freeze / 100.0f, 0.0f, 1.0f);
                }
        );

        ItemProperties.register(
                ModItems.SYRINGE.get(),
                ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "fresh"),
                (stack, level, entity, seed) -> {
                    BloodSample sample = stack.get(ModDataComponents.BLOOD_SAMPLE);

                    if (sample == null) return 0.0f;
                    int fresh = (level != null)
                            ? sample.update(level.getGameTime()).freshness()
                            : sample.freshness();

                    return Math.clamp(fresh / 100.0f, 0.0f, 1.0f);
                }
        );
    }
}