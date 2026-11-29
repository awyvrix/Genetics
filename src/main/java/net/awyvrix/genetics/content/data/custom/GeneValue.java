package net.awyvrix.genetics.content.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashSet;
import java.util.Set;

public record GeneValue(GeneType type, int purity, AllelePair allele) {
    public Set<String> getDominant() {
        Allele dominant = allele.getDominant();
        Set<String> types = new HashSet<>();

        if (dominant == null) {
            Allele first = allele.first();
            Allele second = allele.second();

            if (allele.isBothDominant()) {
                if (first.equals(second)) {
                    types.add(first.type());
                } else {
                    types.add(first.type());
                    types.add(second.type());
                }
            }
        } else {
            types.add(dominant.type());
        }
        return types;
    }

    public boolean expressesAllele(String type) {
        return allele().expressesAllele(type);
    }

    public static final Codec<GeneValue> CODEC = RecordCodecBuilder.create(i -> i.group(
            GeneType.CODEC.fieldOf("type").forGetter(GeneValue::type),
            Codec.intRange(-15, 100).fieldOf("purity").forGetter(GeneValue::purity),
            AllelePair.CODEC.fieldOf("allele").forGetter(GeneValue::allele)
    ).apply(i, GeneValue::new));
}