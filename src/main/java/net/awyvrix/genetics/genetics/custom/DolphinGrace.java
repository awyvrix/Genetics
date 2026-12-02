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

public class DolphinGrace implements Gene {

    @Override
    public void tick(GeneticsContext ctx) {
        applyEffect(ctx.entity(), MobEffects.DOLPHINS_GRACE, 1, ctx.purity() >= 100);
        applyEffect(ctx.entity(), MobEffects.DOLPHINS_GRACE, 0, ctx.purity() >= 65);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        ctx.entity().removeEffect(MobEffects.NIGHT_VISION);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        MobEffectInstance instance = ctx.entity().getEffect(MobEffects.NIGHT_VISION);

        if (instance != null) return instance.endsWithin(300);
        return true;
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.dolphin_grace.description");
    }
}