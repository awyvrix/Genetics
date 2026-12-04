package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;

public class Haste implements Gene {
    private static final ResourceLocation MINING_EFFICIENCY = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "burning_time");

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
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
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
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
    public boolean context(GeneticsContext ctx) {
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
        return new IncubationConditions(6, 4, 1);
    }
    @Override
    public IncubationDirection direction() {
        return IncubationDirection.INCREASE;
    }

    @Override
    public IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.TEMP;
    }

}
