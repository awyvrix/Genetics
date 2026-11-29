package net.awyvrix.genetics.content.data.samples;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

public record MatrixSample(List<GeneValue> genes, int stability) {
    public MatrixSample(GeneValue gene, int stability) {
        this(List.of(gene), stability);
    }

    public boolean isEmpty() {
        return genes.isEmpty();
    }

    public int size() {
        return genes.size();
    }

    public GeneValue gene(int id) {
        return genes.get(id);
    }

    public MatrixSample add(GeneValue gene) {
        if (genes.size() >= 6) {
            throw new IllegalStateException("MatrixSample cannot contain more than 6 genes");
        }

        List<GeneValue> newGenes = new ArrayList<>(genes);
        newGenes.add(gene);

        return new MatrixSample(newGenes, stability);
    }

    public GeneValue getLast() {
        if (genes.isEmpty()) {
            throw new IllegalStateException("Cannot remove gene from empty MatrixSample");
        }

        return genes.getLast();
    }

    public MatrixSample removeLast() {
        if (genes.isEmpty()) {
            throw new IllegalStateException("Cannot remove gene from empty MatrixSample");
        }

        return new MatrixSample(genes.subList(0, genes.size() - 1), stability);
    }

    public MatrixSample clear() {
        return new MatrixSample(List.of(), stability);
    }

    public boolean equals(MatrixSample sample) {
        if (genes.size() != sample.genes.size()) return false;
        for (int i = 0; i < genes.size(); i++) {
            GeneValue o = genes.get(i);
            GeneValue t = sample.genes.get(i);
            if (o.type() != t.type()
                    || o.purity() != t.purity()
                    || o.allele() != t.allele()) return false;
        }
        return true;
    }

    public MatrixSample mapPurity() {
        List<GeneValue> newGenes = new ArrayList<>();

        for (GeneValue gene : genes) {
            newGenes.add(new GeneValue(gene.type(), Math.min(stability, gene.purity()), gene.allele()));
        }
        return new MatrixSample(newGenes, stability);
    }

    public static final Codec<MatrixSample> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    GeneValue.CODEC.listOf()
                            .validate(list ->
                                    list.size() <= 6
                                            ? DataResult.success(list)
                                            : DataResult.error(
                                            () -> "MatrixSample cannot contain more than 6 genes"
                                    )
                            )
                            .fieldOf("genes")
                            .forGetter(MatrixSample::genes),
                    Codec.intRange(0, 100).fieldOf("stability").forGetter(MatrixSample::stability)
            ).apply(instance, MatrixSample::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MatrixSample> STREAM_CODEC =
            StreamCodec.of(
                    (buf, value) -> ByteBufCodecs.fromCodec(MatrixSample.CODEC).encode(buf, value),
                    buf -> ByteBufCodecs.fromCodec(MatrixSample.CODEC).decode(buf)
            );


    public static MatrixSample DEFAULT() {
        return new MatrixSample(new ArrayList<>(), 100);
    }
}