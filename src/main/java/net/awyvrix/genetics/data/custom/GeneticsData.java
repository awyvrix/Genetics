package net.awyvrix.genetics.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.awyvrix.genetics.data.samples.BloodSample;
import net.awyvrix.genetics.data.samples.MatrixSample;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record GeneticsData(Map<GeneType, GeneEntry> dna) {
    public GeneticsData {
        dna = new HashMap<>(dna);
    }

    public GeneValue get(GeneType type) {
        return dna.get(type).gene();
    }

    public boolean contains(GeneType type) {
        return dna.containsKey(type);
    }

    public boolean contains(GeneType type, int purity) {
        if (!contains(type)) return false;
        return dna.get(type).gene().purity() >= purity;
    }

    public BloodSample convertToBlood(int freshness, int freezeTime, long tick) {
        List<GeneValue> genes = new ArrayList<>();

        for (GeneEntry state : dna.values()) {
            genes.add(state.gene());
        }
        return new BloodSample(genes, new Health(freshness, freezeTime, tick));
    }

    public GeneticsData injectMatrix(MatrixSample sample) {
        Map<GeneType, GeneEntry> dna = new HashMap<>(dna());

        for (GeneValue gene : sample.genes()) {
            GeneType type = gene.type();
            if (gene.purity() < 0) {
                if (!dna.containsKey(type)) continue;
                dna.put(type, new GeneEntry(gene, GeneState.REMOVING));
            }
            else dna.put(type, new GeneEntry(gene, GeneState.PENDING));
        }
        return new GeneticsData(dna);
    }

    public GeneticsData removeGene(GeneType type) {
        if (!dna.containsKey(type)) return this;
        Map<GeneType, GeneEntry> dna = new HashMap<>(this.dna);
        dna.put(type, new GeneEntry(dna.get(type).gene(), GeneState.REMOVING));
        return new GeneticsData(dna);
    }

    public GeneticsData resetGenes() {
        Map<GeneType, GeneEntry> dna = new HashMap<>();
        for (GeneType type : this.dna.keySet()) {
            GeneEntry entry = this.dna.get(type);
            dna.put(type, new GeneEntry(entry.gene(), GeneState.PENDING));
        }
        return new GeneticsData(dna);
    }

    public static final Codec<GeneticsData> CODEC =
            RecordCodecBuilder.create(instance ->
                    instance.group(
                            Codec.unboundedMap(GeneType.CODEC, GeneEntry.CODEC).fieldOf("dna").forGetter(GeneticsData::dna)
                    ).apply(instance, GeneticsData::new)
            );
}