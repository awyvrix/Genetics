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
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class WaterBreathing implements Gene {
    private static final ResourceLocation OXYGEN_BONUS = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "oxygen_bonus");

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        double max = gene.expressesAllele("a") ? 0.5 : 1.5;
        double spd = mapValue(0, max, gene.purity());

        setModifier(entity, Attributes.OXYGEN_BONUS, OXYGEN_BONUS, spd);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        setModifier(entity, Attributes.OXYGEN_BONUS, OXYGEN_BONUS, false);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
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
        return Component.translatable("gene.genetics.oxygen_bonus.description");
    }
}