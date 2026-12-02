package net.awyvrix.genetics.registry;

import net.awyvrix.genetics.data.ModDataAttachments;
import net.awyvrix.genetics.data.custom.GeneState;
import net.awyvrix.genetics.data.custom.GeneType;
import net.awyvrix.genetics.data.custom.GeneticsData;
import net.awyvrix.genetics.geneEffects.interfaces.Gene;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public final class GenesManager {
    private final GenesRegistry genesRegistry;

    public GenesManager(GenesRegistry genesRegistry) {
        this.genesRegistry = genesRegistry;
    }

    public void tick(Level level) {
        if (level == null || level.isClientSide()) return;
        for (Player player : level.players()) {
            if (player instanceof ServerPlayer serverPlayer) {
                Map<GeneType, GeneState> dna = serverPlayer.getData(ModDataAttachments.GENETICS_DATA).dna();

                if (dna == null || dna.isEmpty()) continue;
                for (GeneType type : dna.keySet()) {
                    Gene geneEffect = genesRegistry.get(type);

                    if (geneEffect == null) continue;
                    GeneState gene = dna.get(type);

                    if (!gene.applied()) {
                        geneEffect.apply(serverPlayer, gene.gene());

                        Map<GeneType, GeneState> newMap = new HashMap<>(dna);
                        newMap.replace(type, new GeneState(gene.gene(), true));
                        serverPlayer.setData(ModDataAttachments.GENETICS_DATA, new GeneticsData(newMap));
                    }
                    if (geneEffect.context(serverPlayer)) {
                        geneEffect.tick(level, serverPlayer, gene.gene());
                    }
                }
            }
        }
    }
}