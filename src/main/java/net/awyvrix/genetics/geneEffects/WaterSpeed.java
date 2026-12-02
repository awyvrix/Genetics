package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class WaterSpeed implements Gene {
    private static final ResourceLocation WATER_MOVEMENT_EFFICIENCY = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "water_movement_efficiency");

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {
        double max = gene.expressesAllele("a") ? 0.7 : 1.0;
        double spd = mapValue(0, max, gene.purity());

        setModifier(entity, Attributes.WATER_MOVEMENT_EFFICIENCY, WATER_MOVEMENT_EFFICIENCY, spd);
    }

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
        setModifier(entity, Attributes.WATER_MOVEMENT_EFFICIENCY, WATER_MOVEMENT_EFFICIENCY, false);
    }

    @Override
    public boolean context(LivingEntity entity) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 80.0,
                "b", 20.0
        );
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.water_speed.description");
    }
}