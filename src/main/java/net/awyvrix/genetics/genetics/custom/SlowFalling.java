package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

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
        entity.removeEffect(MobEffects.NIGHT_VISION);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        MobEffectInstance instance = entity.getEffect(MobEffects.NIGHT_VISION);

        if (instance != null) return instance.endsWithin(300);
        return true;
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.slow_falling.description");
    }
}