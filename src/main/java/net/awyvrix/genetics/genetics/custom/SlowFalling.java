package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

import static net.awyvrix.genetics.util.EffectUtil.applyEffect;

public class SlowFalling implements Gene {

    @Override
    public void tick(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        applyEffect(entity, MobEffects.SLOW_FALLING, 0, gene.purity() >= 60);
        applyEffect(entity, MobEffects.SLOW_FALLING, 1, gene.purity() >= 100);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        entity.removeEffect(MobEffects.SLOW_FALLING);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        MobEffectInstance instance = entity.getEffect(MobEffects.SLOW_FALLING);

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
        return new IncubationConditions(7, 7, 6);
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
        return "gene.genetics.slow_falling.description";
    }
}