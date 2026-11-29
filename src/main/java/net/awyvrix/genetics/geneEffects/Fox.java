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

public class Fox implements Gene {

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {}

    @Override
    public void tick(LivingEntity entity, GeneValue gene) {
        GeneticsData data = entity.getData(ModDataAttachments.GENETICS_DATA);
        Map<GeneType, GeneState> dna = new HashMap<>(data.dna());
        dna.remove(GeneType.FOX);

        entity.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(dna));
        entity.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 0, true, false, false));

        if (!(entity instanceof ServerPlayer player)) return;
        player.displayClientMessage(Component.translatable("gene.genetics.cat.message").withStyle(ChatFormatting.RED), true);
    }

    @Override
    public void remove(LivingEntity player, GeneValue gene) {}

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.fox.description");
    }
}