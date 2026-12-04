package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class Strength implements Gene {
    private static final ResourceLocation ATTACK_DAMAGE = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "attack_damage");

    @Override
    public void apply(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneValue gene = ctx.gene();
        double max = gene.expressesAllele("a") ? 2 :
                gene.expressesAllele("b") ? 3 :
                gene.expressesAllele("c") ? 4 :
                gene.expressesAllele("d") ? 4 : 2;
                
        double str = mapValue(0, max, (double) gene.purity() / 200);
        setModifier(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE, str);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        entity.removeEffect(MobEffects.DAMAGE_BOOST);
    }

    @Override
    public boolean context(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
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
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(9, 6, 8);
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
        return "gene.genetics.strength.description";
    }
}