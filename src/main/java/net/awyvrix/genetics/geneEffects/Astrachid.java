package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.content.inits.ModDamageTypes;
import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneState;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.awyvrix.genetics.util.VisualUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public class Astrachid implements Gene {

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {}

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
        GeneticsData data = entity.getData(ModDataAttachments.GENETICS_DATA);
        Map<GeneType, GeneState> dna = new HashMap<>(data.dna());
        dna.remove(GeneType.ASTRACHID);
        remove(entity, gene);

        entity.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(dna));
        entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 6000, 9, true, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.POISON, 6000, 9, true, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.HARM, 6000, 0, true, false, false));

        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("gene.genetics.astrachid.message").withStyle(ChatFormatting.RED), true);
            player.connection.send(new ClientboundSoundPacket((Holder<SoundEvent>) ModSounds.REJECT_LETHAL, SoundSource.PLAYERS,
                    player.getX(), player.getY(), player.getZ(),
                    100.0F, 1.0F, player.getRandom().nextLong()
            ));
        }

        var damageSource = entity.damageSources().source(ModDamageTypes.ASTRACHID);
        entity.hurt(damageSource, Float.MAX_VALUE);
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