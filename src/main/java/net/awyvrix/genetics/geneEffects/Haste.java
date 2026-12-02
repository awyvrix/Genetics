package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;

public class Haste implements Gene {
    private static final ResourceLocation MINING_EFFICIENCY = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "burning_time");

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {
        double spd = (double) gene.purity() / 25;

        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.MINING_EFFICIENCY, MINING_EFFICIENCY, spd * 0.7);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.MINING_EFFICIENCY, MINING_EFFICIENCY, spd);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.MINING_EFFICIENCY, MINING_EFFICIENCY, spd * 1.3);
        }
    }

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.MINING_EFFICIENCY, MINING_EFFICIENCY, false);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.MINING_EFFICIENCY, MINING_EFFICIENCY, false);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.MINING_EFFICIENCY, MINING_EFFICIENCY, false);
        }
    }

    @Override
    public boolean context(LivingEntity entity) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 65.0,
                "b", 25.0,
                "c", 10.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(7, 4, 1);
    }
}