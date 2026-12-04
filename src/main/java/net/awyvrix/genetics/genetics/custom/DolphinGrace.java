package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.Map;

import static net.awyvrix.genetics.util.EffectUtil.applyEffect;

public class DolphinGrace implements Gene {

    @Override
    public void tick(GeneticsContext ctx) {
        applyEffect(ctx.entity(), MobEffects.DOLPHINS_GRACE, 1, ctx.purity() >= 100);
        applyEffect(ctx.entity(), MobEffects.DOLPHINS_GRACE, 0, ctx.purity() >= 65);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        ctx.entity().removeEffect(MobEffects.DOLPHINS_GRACE);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        MobEffectInstance instance = ctx.entity().getEffect(MobEffects.DOLPHINS_GRACE);

        if (instance != null) return instance.endsWithin(300);
        return true;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 70.0,
                "b", 30.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(7, 8, 6);
    }

    @Override
    public IncubationDirection direction() {
        return IncubationDirection.INCREASE;
    }

    @Override
    public IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.HV;
    }

    @Override
    public String description() {
        return "gene.genetics.dolphin_grace.description";
    }
}