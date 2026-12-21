package net.awyvrix.genetics.genetics;

import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.*;
import net.awyvrix.genetics.registry.DropRegistry;
import net.awyvrix.genetics.registry.GenesRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public final class GenesManager {
    private final GenesRegistry genesRegistry;

    public GenesManager(GenesRegistry genesRegistry) {
        this.genesRegistry = genesRegistry;
    }

    public void tick(ServerLevel level) {
        if (level == null || level.isClientSide()) return;

        for (Entity e : level.getAllEntities()) {
            if (e instanceof LivingEntity entity && entity.hasData(ModDataAttachments.GENETICS_DATA)) {
                Map<GeneType, GeneEntry> dna = entity.getData(ModDataAttachments.GENETICS_DATA).dna();

                if (dna == null || dna.isEmpty()) continue;
                Map<GeneType, GeneEntry> updatedMap = null;

                for (Map.Entry<GeneType, GeneEntry> entry : dna.entrySet()) {
                    GeneType type = entry.getKey();
                    Gene geneEffect = genesRegistry.get(type);

                    for (GeneType target : DropRegistry.get(entity)) if (target.equals(type)) return;
                    if (geneEffect == null) continue;
                    GeneEntry state = entry.getValue();
                    GeneValue gene = state.gene();
                    GeneticsContext ctx = new GeneticsContext(level, entity, gene);

                    switch (state.state()) {
                        case GeneState.PENDING -> {
                            geneEffect.apply(ctx);
                            if (updatedMap == null) updatedMap = new HashMap<>(dna);
                            updatedMap.put(type, new GeneEntry(gene, GeneState.ACTIVE));
                        }
                        case GeneState.REMOVING -> {
                            geneEffect.remove(ctx);
                            if (updatedMap == null) updatedMap = new HashMap<>(dna);
                            updatedMap.remove(type);
                            continue;
                        }
                    }

                    if (geneEffect.context(ctx)) {
                        geneEffect.tick(ctx);
                    }
                }

                if (updatedMap != null) {
                    entity.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(updatedMap));
                }
            }
        }
    }
}