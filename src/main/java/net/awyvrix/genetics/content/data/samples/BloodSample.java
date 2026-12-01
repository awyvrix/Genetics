package net.awyvrix.genetics.content.data.samples;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.awyvrix.genetics.content.data.custom.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

public record BloodSample(List<GeneValue> genes, Health health) {
    public BloodSample() {
        this(List.of(new GeneValue(GeneType.FILLED, 1, new AllelePair(
                new Allele("a", false),
                new Allele("a", false)
        ))), new Health(100, 0, -1));
    }

    public BloodSample(int freshness, int freezeTime, long tick) {
        this(List.of(new GeneValue(GeneType.FILLED, 1, new AllelePair(
                new Allele("a", false),
                new Allele("a", false)
        ))), new Health(freshness, freezeTime, tick));
    }

    public BloodSample(GeneValue gene, int health, int freezeTime) {
        this(List.of(gene), new Health(health, freezeTime, -1));
    }

    public BloodSample(List<GeneValue> gene, int health, int freezeTime) {
        this(gene, new Health(health, freezeTime, -1));
    }

    public GeneValue gene(int id) {
        return genes.get(id);
    }

    public boolean isEmpty() {
        return genes.isEmpty();
    }

    public int size() {
        return genes.size();
    }

    public BloodSample removeLast() {
        if (genes.isEmpty()) throw new IllegalStateException("Cannot remove gene from empty BloodSample");
        return new BloodSample(genes.subList(0, genes.size() - 1), health);
    }

    public BloodSample add(GeneValue gene) {
        if (genes.size() >= 6) throw new IllegalStateException("BloodSample cannot contain more than 6 genes");
        List<GeneValue> newGenes = new ArrayList<>(genes);
        newGenes.add(gene);

        return new BloodSample(newGenes, health);
    }

    public BloodSample copy() {
        return new BloodSample(genes, health);
    }

    public BloodSample increaseFreshness(int v) {
        return new BloodSample(genes, health.increaseFreshness(v));
    }

    public BloodSample increaseFreezeTime(int v, long tick) {
        return new BloodSample(genes, health.increaseFreezeTime(v, tick));
    }

    public BloodSample update(long tick) {
        return new BloodSample(genes, health.update(tick));
    }

    public int freezeTime() {
        return health.freezeTime();
    }

    public int freshness() {
        return health.freshness();
    }

    public static final Codec<BloodSample> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    GeneValue.CODEC.listOf()
                            .validate(list ->
                                    list.size() <= 3
                                            ? DataResult.success(list)
                                            : DataResult.error(
                                            () -> "BloodSample cannot contain more than 3 genes"
                                    )
                            )
                            .fieldOf("blood_genes")
                            .forGetter(BloodSample::genes),
                    Health.CODEC.fieldOf("freshness").forGetter(BloodSample::health)
            ).apply(instance, BloodSample::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BloodSample> STREAM_CODEC =
            StreamCodec.of(
                    (buf, value) -> ByteBufCodecs.fromCodec(BloodSample.CODEC).encode(buf, value),
                    buf -> ByteBufCodecs.fromCodec(BloodSample.CODEC).decode(buf)
            );

    public static BloodSample DEFAULT() {
        return new BloodSample(List.of(), new Health(100, 10, -1));
    }
}