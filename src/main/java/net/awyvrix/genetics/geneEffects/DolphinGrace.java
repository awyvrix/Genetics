package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import static net.awyvrix.genetics.util.EffectUtil.applyEffect;

public class DolphinGrace implements Gene {

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {}

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
        applyEffect(entity, MobEffects.DOLPHINS_GRACE, 1, gene.purity() >= 100);
        applyEffect(entity, MobEffects.DOLPHINS_GRACE, 0, gene.purity() >= 65);
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
        entity.removeEffect(MobEffects.NIGHT_VISION);
    }

    @Override
    public boolean context(LivingEntity entity) {
        MobEffectInstance instance = entity.getEffect(MobEffects.NIGHT_VISION);

        if (instance != null) return instance.endsWithin(300);
        return true;
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.dolphin_grace.description");
    }
}