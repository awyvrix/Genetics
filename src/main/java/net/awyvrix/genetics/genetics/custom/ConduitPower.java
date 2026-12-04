package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

import static net.awyvrix.genetics.util.EffectUtil.applyEffect;

public class ConduitPower implements Gene {

    @Override
    public void apply(GeneticsContext ctx) {}

    @Override
    public void tick(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        applyEffect(entity, MobEffects.CONDUIT_POWER, 1, ctx.purity() >= 100);
        applyEffect(entity, MobEffects.CONDUIT_POWER, 0, ctx.purity() >= 65);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        entity.removeEffect(MobEffects.CONDUIT_POWER);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        MobEffectInstance instance = ctx.entity().getEffect(MobEffects.CONDUIT_POWER);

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
        return new IncubationConditions(7, 8, 7);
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
        return "gene.genetics.conduit_power.description";
    }
}