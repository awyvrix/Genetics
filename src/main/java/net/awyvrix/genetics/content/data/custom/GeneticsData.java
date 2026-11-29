package net.awyvrix.genetics.content.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.awyvrix.genetics.content.data.samples.BloodSample;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record GeneticsData(Map<GeneType, GeneState> dna) {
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

        for (GeneState state : dna.values()) {
            genes.add(state.gene());
        }
        return new BloodSample(genes, new Health(freshness, freezeTime, tick));
    }

    public static final Codec<GeneticsData> CODEC =
            RecordCodecBuilder.create(instance ->
                    instance.group(
                            Codec.unboundedMap(GeneType.CODEC, GeneState.CODEC).fieldOf("dna").forGetter(GeneticsData::dna)
                    ).apply(instance, GeneticsData::new)
            );
}