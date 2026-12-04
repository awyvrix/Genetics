package net.awyvrix.genetics.util;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class EffectUtil {
    public static void applyEffect(LivingEntity entity, Holder<MobEffect> effect, int level, boolean isNeeded) {
        if (effect == null) return;
        if (isNeeded) {
            entity.addEffect(new MobEffectInstance(effect, 600, level, true, false, false));
        }
    }

    public static void applyEffect(LivingEntity entity, Holder<MobEffect> effect, int level) {
        if (effect == null) return;
        entity.addEffect(new MobEffectInstance(effect, 600, level, true, false, false));
    }

    public static void applyEffect(LivingEntity entity, Holder<MobEffect> effect, int level, int duration) {
        if (effect == null) return;
        entity.addEffect(new MobEffectInstance(effect, duration, level, true, false, false));
    }
}
