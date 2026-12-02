package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

import java.util.Map;

import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class Saturation implements Gene {

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {
    }

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
    }

    @Override
    public boolean context(LivingEntity entity) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 60.0,
                "b", 30.0,
                "c", 10.0
        );
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.saturation.description");
    }

    @Override
    public void event(Event event) {
        if (event instanceof LivingEntityUseItemEvent.Finish e) {
            if (e.getEntity() instanceof ServerPlayer player) {
                ItemStack itemStack = e.getItem();

                if (itemStack.has(DataComponents.FOOD)) {
                    GeneticsData data = player.getData(ModDataAttachments.GENETICS_DATA);
                    FoodProperties foodProperties = itemStack.get(DataComponents.FOOD);

                    if (!data.contains(GeneType.FIRE_RESISTANCE)) return;
                    GeneValue gene = data.get(GeneType.FIRE_RESISTANCE);
                    float modifier = (float) mapValue(1, 2, gene.purity());

                    if (foodProperties == null) return;
                    int nutrition = Math.round(foodProperties.nutrition() * modifier);
                    float saturation = foodProperties.saturation() * modifier;

                    if (data.dna().get(GeneType.SATURATION).gene().allele().expressesAllele("a")) {
                        player.getFoodData().eat((int) Math.round(nutrition * 0.7), (float) (saturation * 0.7));
                    } else {
                        player.getFoodData().eat(nutrition, saturation);
                    }
                }
            }
        }
    }
}