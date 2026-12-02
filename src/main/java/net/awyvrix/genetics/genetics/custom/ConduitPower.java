package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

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
        entity.removeEffect(MobEffects.NIGHT_VISION);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        MobEffectInstance instance = ctx.entity().getEffect(MobEffects.NIGHT_VISION);

        if (instance != null) return instance.endsWithin(300);
        return true;
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.conduit_power.description");
    }
}