package net.awyvrix.genetics.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public class VisualUtil {
    public static void spawnParticles(Level level, BlockPos pos, SimpleParticleType particle) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        serverLevel.sendParticles(particle, pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5, 15, 0.2, 0.2, 0.2, 0.02);
    }

    public static void playSound(Level level, BlockPos pos, SoundEvent soundEvent) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        serverLevel.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 0.6f, 1.0f);
    }

    public static void playSound(Level level, BlockPos pos, SoundEvent soundEvent, float volume, float pitch) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        serverLevel.playSound(null, pos, soundEvent, SoundSource.BLOCKS, volume, pitch);
    }

    public static void playSound(ServerPlayer player, Level level, BlockPos pos, SoundEvent soundEvent, float volume, float pitch) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        serverLevel.playSound(player, pos, soundEvent, SoundSource.BLOCKS, volume, pitch);
    }
}
