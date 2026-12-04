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

public class NightVision implements Gene {
    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        applyEffect(entity, MobEffects.BLINDNESS, 0, gene.purity() < 30);
    }


    @Override
    public void tick(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        applyEffect(entity, MobEffects.NIGHT_VISION, 0, gene.purity() >= 60);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        entity.removeEffect(MobEffects.NIGHT_VISION);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        MobEffectInstance night_vision = entity.getEffect(MobEffects.NIGHT_VISION);

        if (night_vision != null) return night_vision.endsWithin(300);
        return true;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 100.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(6, 7, 4);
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
        return "gene.genetics.night_vision.description";
    }
}