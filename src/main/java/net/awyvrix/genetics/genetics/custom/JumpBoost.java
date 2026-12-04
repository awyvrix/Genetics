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
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class JumpBoost implements Gene {
    private static final ResourceLocation JUMP_BOOST = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "jump_boost");
    private static final ResourceLocation SAFE_FALL_DISTANCE = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "safe_fall_distance");

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        double jmp = mapValue(0, 0.58, gene.purity());
        double fdc = mapValue(0, 6, gene.purity());

        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, jmp);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, jmp);
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, fdc);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, fdc);
        }
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, false);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, false);
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, false);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, false);
        }
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 75.0,
                "b", 20.0,
                "c", 5.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(8, 7, 5);
    }

    @Override
    public IncubationDirection direction() {
        return IncubationDirection.INCREASE;
    }

    @Override
    public IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.TEMP;
    }

    @Override
    public String description() {
        return "gene.genetics.jump_boost.description";
    }
}