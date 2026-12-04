package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.EffectUtil.applyEffect;

public class Anthro implements Gene {
    private static final ResourceLocation MAX_HP = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "max_hp");
    private static final ResourceLocation ATTACK_DAMAGE = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "attack_damage");
    private static final ResourceLocation MOVEMENT_SPEED = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "movement_speed");
    private static final ResourceLocation SNEAKING_SPEED = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "sneaking_speed");

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        if (ctx.purity() >= 100) {
            setModifier(entity, Attributes.MAX_HEALTH, MAX_HP, 20);
            setModifier(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE, 3);
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, 0.08);
            setModifier(entity, Attributes.SNEAKING_SPEED, SNEAKING_SPEED, 0.2);
        }
    }

    @Override
    public void tick(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        Holder<MobEffect> defaultEffect = ctx.purity() == 100 ? MobEffects.REGENERATION : MobEffects.POISON;
        applyEffect(entity, defaultEffect, 0);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        if (ctx.purity() >= 100) {
            setModifier(entity, Attributes.MAX_HEALTH, MAX_HP, false);
            setModifier(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE, false);
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED, false);
            setModifier(entity, Attributes.SNEAKING_SPEED, SNEAKING_SPEED, false);
        }
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        MobEffectInstance instance = entity.getEffect(MobEffects.REGENERATION);
        MobEffectInstance instance2 = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);

        if (instance != null) return instance.endsWithin(300);
        if (instance2 != null) return instance2.endsWithin(300);
        return true;
    }

    @Override
    public void event(Event event) {
        if (!(event instanceof LivingEvent ev)) return;
        GeneticsData data = ev.getEntity().getData(ModDataAttachments.GENETICS_DATA);

        if (!data.contains(GeneType.ANTHRO, 100)) return;
        if (event instanceof LivingFallEvent e) {
            e.setCanceled(true);
        } else if (event instanceof LivingDamageEvent.Post e) {
            if (data.contains(GeneType.ANTHRO, 100) && e.getNewDamage() > 5) applyEffect(e.getEntity(), MobEffects.REGENERATION, 3, 1);
        }
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 70.0,
                "b", 25.0,
                "c", 5.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(9, 7, 8);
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
        return "gene.genetics.anthro.description";
    }
}