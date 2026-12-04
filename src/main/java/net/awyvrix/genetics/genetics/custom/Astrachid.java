package net.awyvrix.genetics.genetics.custom;

import net.awyvrix.genetics.content.inits.ModDamageTypes;
import net.awyvrix.genetics.content.processing.incubation.IncubationConditions;
import net.awyvrix.genetics.content.processing.incubation.IncubationDirection;
import net.awyvrix.genetics.content.processing.incubation.IncubationPrimalValue;
import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.genetics.Gene;
import net.awyvrix.genetics.genetics.GeneticsContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

public class Astrachid implements Gene {

    @Override
    public void apply(GeneticsContext ctx) {
        if (!(ctx.entity() instanceof ServerPlayer player)) return;
        player.displayClientMessage(Component.translatable("gene.genetics.astrachid.message").withStyle(ChatFormatting.RED), true);
    }

    @Override
    public void tick(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneticsData data = entity.getData(ModDataAttachments.GENETICS_DATA).removeGene(GeneType.ASTRACHID);
        entity.setData(ModDataAttachments.GENETICS_DATA, data);

        entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 6000, 9, true, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.POISON, 6000, 9, true, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.HARM, 6000, 0, true, false, false));

        DamageSource damageSource = entity.damageSources().source(ModDamageTypes.ASTRACHID);
        entity.hurt(damageSource, Float.MAX_VALUE);
    }

    @Override
    public void remove(GeneticsContext ctx) {
        if (!(ctx.entity() instanceof ServerPlayer player)) return;
        player.displayClientMessage(Component.translatable("gene.genetics.astrachid.chat_message").withStyle(ChatFormatting.RED), false);
        player.connection.send(new ClientboundSoundPacket((Holder<SoundEvent>) ModSounds.REJECT_LETHAL, SoundSource.PLAYERS,
                player.getX(), player.getY(), player.getZ(),
                100.0F, 1.0F, player.getRandom().nextLong()
        ));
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
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(10, 2, 10);
    }

    @Override
    public IncubationDirection direction() {
        return IncubationDirection.INCREASE;
    }

    @Override
    public IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.HV;
    }

    @Override
    public String description() {
        return "gene.genetics.astrachid.description";
    }
}