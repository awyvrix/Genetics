package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.content.data.ModDataAttachments;
import net.awyvrix.genetics.content.data.custom.GeneState;
import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.awyvrix.genetics.content.data.custom.GeneticsData;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public class Astrachid implements Gene {

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {}

    @Override
    public void tick(LivingEntity entity, GeneValue gene) {
        GeneticsData data = entity.getData(ModDataAttachments.GENETICS_DATA);
        Map<GeneType, GeneState> dna = new HashMap<>(data.dna());
        dna.remove(GeneType.ASTRACHID);

        entity.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(dna));
        entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 6000, 9, true, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.POISON, 6000, 9, true, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.HARM, 6000, 0, true, false, false));

        if (!(entity instanceof ServerPlayer player)) return;
        player.displayClientMessage(Component.translatable("gene.genetics.astrachid.message").withStyle(ChatFormatting.RED), true);
    }

    @Override
    public void remove(LivingEntity entity, GeneValue gene) {
        if (!(entity instanceof ServerPlayer player)) return;
        player.displayClientMessage(Component.translatable("gene.genetics.astrachid.chat_message").withStyle(ChatFormatting.RED), false);
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "x", 10.0,
                "k", 10.0,
                "j", 10.0,
                "i", 10.0,
                "q", 10.0,
                "w", 10.0,
                "r", 10.0,
                "v", 10.0,
                "z", 10.0,
                "t", 10.0
        );
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.astrachid.description");
    }
}