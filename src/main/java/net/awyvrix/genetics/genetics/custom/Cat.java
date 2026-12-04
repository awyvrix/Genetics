package net.awyvrix.genetics.genetics.custom;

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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

public class Cat implements Gene {

    @Override
    public void tick(GeneticsContext ctx) {
        LivingEntity entity = ctx.entity();
        GeneticsData data = entity.getData(ModDataAttachments.GENETICS_DATA).removeGene(GeneType.CAT);
        entity.setData(ModDataAttachments.GENETICS_DATA, data);
        entity.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 0, true, false, false));

        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("gene.genetics.cat.message").withStyle(ChatFormatting.RED), true);
            player.connection.send(new ClientboundSoundPacket((Holder<SoundEvent>) ModSounds.REJECT, SoundSource.PLAYERS,
                    player.getX(), player.getY(), player.getZ(),
                    100.0F, 1.0F, player.getRandom().nextLong()
            ));
        }
    }

    @Override
    public void remove(GeneticsContext ctx) {
        if (!(ctx.entity() instanceof ServerPlayer player)) return;
        player.playSound(ModSounds.REJECT.get());
    }

    @Override
    public Map<String, Double> alleles() {
        return Map.of(
                "a", 100.0
        );
    }

    @Override
    public IncubationConditions incubationConditions() {
        return new IncubationConditions(3, 6, 2);
    }

    @Override
    public IncubationDirection direction() {
        return IncubationDirection.DECREASE;
    }

    @Override
    public IncubationPrimalValue incubationPrimalValue() {
        return IncubationPrimalValue.TEMP;
    }

    @Override
    public String description() {
        return "gene.genetics.cat.description";
    }
}