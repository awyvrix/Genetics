package net.awyvrix.genetics.geneEffects;

import net.awyvrix.genetics.content.sounds.ModSounds;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneState;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneValue;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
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

public class Fox implements Gene {

    @Override
    public void apply(LivingEntity entity, GeneValue gene) {}

    @Override
    public void tick(Level level, LivingEntity entity, GeneValue gene) {
        GeneticsData data = entity.getData(ModDataAttachments.GENETICS_DATA);
        Map<GeneType, GeneState> dna = new HashMap<>(data.dna());
        dna.remove(GeneType.FOX);
        remove(entity, gene);

        entity.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(dna));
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
    public void remove(LivingEntity player, GeneValue gene) {
        player.playSound(ModSounds.REJECT.get());
    }

    @Override
    public Component description() {
        return Component.translatable("gene.genetics.fox.description");
    }
}