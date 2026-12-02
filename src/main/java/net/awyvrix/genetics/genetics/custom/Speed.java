package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;

public class Speed implements Gene {
    private static final ResourceLocation MOVEMENT_SPEED = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "movement_speed");
    private static final ResourceLocation MOVEMENT_EFFICIENCY = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "movement_efficiency");

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        double spd = (double) gene.purity() / 200;
        double efc = (double) gene.purity() / 100;

        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, spd * 0.7);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, spd);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, spd * 1.3);
        }
        if (gene.expressesAllele("d")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, spd * 1.3);
            setModifier(entity, Attributes.MOVEMENT_EFFICIENCY, MOVEMENT_EFFICIENCY, efc);
        }
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, false);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, false);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, false);
        }
        if (gene.expressesAllele("d")) {
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, false);
            setModifier(entity, Attributes.MOVEMENT_EFFICIENCY, MOVEMENT_EFFICIENCY, false);
        }
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 60.0,
                "b", 30.0,
                "c", 8.0,
                "d", 2.0
        );
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.speed.description");
    }
}