package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.Set;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.EffectUtil.applyEffect;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class Strength implements Gene {
    private static final ResourceLocation ATTACK_DAMAGE = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "attack_damage");

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {
        double max = gene.expressesAllele("a") ? 2 :
                gene.expressesAllele("b") ? 3 :
                gene.expressesAllele("c") ? 4 :
                gene.expressesAllele("d") ? 4 : 2;
                
        double str = mapValue(0, max, (double) gene.purity() / 200);
        setModifier(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE, str);
    }

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
        
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
        entity.removeEffect(MobEffects.DAMAGE_BOOST);
    }

    @Override
    public boolean context(LivingEntity entity) {
        MobEffectInstance instance = entity.getEffect(MobEffects.DAMAGE_BOOST);
        MobEffectInstance instanceBad = entity.getEffect(MobEffects.WEAKNESS);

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
    public Component description() {
        return Component.translatable("gene.genetics.strength.description");
    }

    public void addEffect(LivingEntity entity, int purity, Set<String> type) {
        Holder<MobEffect> defaultEffect = purity >= 35 ? null : MobEffects.WEAKNESS;
        int level = purity == 100 ? 1 : 0;

        if (type.contains("a")) {
            applyEffect(entity, defaultEffect, level-1);
        }
        if (type.contains("b")) {
            applyEffect(entity, defaultEffect, level);
        }
        if (type.contains("c")) {
            applyEffect(entity, MobEffects.HUNGER, level);
        }
        if (type.contains("d")) {
            applyEffect(entity, defaultEffect, level+1);
        }
    }
}