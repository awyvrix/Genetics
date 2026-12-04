package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.Set;

import static net.awyvrix.genetics.util.EffectUtil.applyEffect;

public class Regeneration implements Gene {

    @Override
    public void tick(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        addEffect(entity, gene.purity(), gene.getDominant());
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        entity.removeEffect(MobEffects.REGENERATION);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        MobEffectInstance instance = entity.getEffect(MobEffects.REGENERATION);
        MobEffectInstance instanceBad = entity.getEffect(MobEffects.HUNGER);

        if (instance != null) return instance.endsWithin(300);
        if (instanceBad != null) return instanceBad.endsWithin(300);
        return true;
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
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(8, 7, 8);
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
        return "gene.genetics.regeneration.description";
    }

    public void addEffect(LivingEntity entity, int purity, Set<String> type) {
        Holder<MobEffect> defaultEffect = purity >= 35 ? MobEffects.REGENERATION : MobEffects.POISON;
        int level = purity == 100 ? 1 : 0;

        if (type.contains("a")) {
            applyEffect(entity, defaultEffect, level-1);
        }
        if (type.contains("b")) {
            if (entity.hurtTime > 0) applyEffect(entity, defaultEffect, level);
        }
        if (type.contains("c")) {
            applyEffect(entity, defaultEffect, level+1);
            applyEffect(entity, MobEffects.HUNGER, level);
        }
        if (type.contains("d")) {
            applyEffect(entity, defaultEffect, level+1);
        }
    }
}