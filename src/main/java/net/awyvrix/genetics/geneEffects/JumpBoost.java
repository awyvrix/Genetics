package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.Map;

import static net.awyvrix.genetics.util.AttributeUtil.setModifier;
import static net.awyvrix.genetics.util.MathUtil.mapValue;

public class JumpBoost implements Gene {
    private static final ResourceLocation JUMP_BOOST = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "jump_boost");
    private static final ResourceLocation SAFE_FALL_DISTANCE = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, "safe_fall_distance");

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {
        double jmp = mapValue(0, 0.58, gene.purity());
        double fdc = mapValue(0, 6, gene.purity());

        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, jmp);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, jmp);
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, fdc);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, fdc);
        }
    }

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
        if (gene.expressesAllele("a")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, false);
        }
        if (gene.expressesAllele("b")) {
            setModifier(entity, Attributes.JUMP_STRENGTH, JUMP_BOOST, false);
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, false);
        }
        if (gene.expressesAllele("c")) {
            setModifier(entity, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_DISTANCE, false);
        }
    }

    @Override
    public boolean context(LivingEntity entity) {
        return false;
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 75.0,
                "b", 20.0,
                "c", 5.0
        );
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.jump_boost.description");
    }
}