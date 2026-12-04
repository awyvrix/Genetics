package net.awyvrix.genetics.genetics;

import net.awyvrix.genetics.data.custom.GeneValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public record GeneticsContext(ServerLevel level, LivingEntity entity, GeneValue gene) {
    public int purity() {
        return gene.purity();
    }
}