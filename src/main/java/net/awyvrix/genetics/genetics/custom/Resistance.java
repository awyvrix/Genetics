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

public class Resistance implements Gene {
    private static final ResourceLocation ARMOR = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "armor");
    private static final ResourceLocation ARMOR_TOUGHNESS = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "armor_toughness");
    private static final ResourceLocation KNOCKBACK_RESISTANCE = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "knockback_resistance");

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        double arm = mapValue(0, 8, gene.purity());
        double tgh = mapValue(0, 3, gene.purity());
        double kcb = mapValue(0, 20, gene.purity());

        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.ARMOR, ARMOR, arm);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS, tgh);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, kcb);
        }
        if (gene.expressesAllele("d")) {
            setModifier(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS, tgh);
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, kcb);
        }
        if (gene.expressesAllele("e")) {
            setModifier(entity, Attributes.ARMOR, ARMOR, arm);
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, kcb);
        }
        if (gene.expressesAllele("f")) {
            setModifier(entity, Attributes.ARMOR, ARMOR, arm);
            setModifier(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS, tgh);
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, kcb);
        }
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.ARMOR, ARMOR, false);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS, false);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, false);
        }
        if (gene.expressesAllele("d")) {
            setModifier(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS, false);
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, false);
        }
        if (gene.expressesAllele("e")) {
            setModifier(entity, Attributes.ARMOR, ARMOR, false);
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, false);
        }
        if (gene.expressesAllele("f")) {
            setModifier(entity, Attributes.ARMOR, ARMOR, false);
            setModifier(entity, Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS, false);
            setModifier(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, false);
        }
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 57.0,
                "b", 25.0,
                "c", 12.0,
                "d", 4.0,
                "e", 1.7,
                "f", 0.3
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(8, 6, 9);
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
        return "gene.genetics.resistance.description";
    }
}