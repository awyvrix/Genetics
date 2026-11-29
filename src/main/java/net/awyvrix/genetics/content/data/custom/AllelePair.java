package net.awyvrix.genetics.content.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import javax.annotation.Nullable;

// a = false; A = true;
public record AllelePair(Allele first, Allele second) {

    @Nullable
    public Allele getDominant() {
        if (first.isDominant()) return first;
        if (second.isDominant()) return second;
        return null;
    }

    public Allele[] getActive() {
        Allele[] alleles = new Allele[3];
        if (first.isDominant()) {
            alleles[1] = first;
            return alleles;
        } else if (second.isDominant()) {
            alleles[1] = second;
            return alleles;
        }
        alleles[1] = first;
        alleles[2] = second;
        return alleles;
    }

    public boolean expressesAllele(String type) {
        return isBothSame() ? first().type().equals(type) || second().type().equals(type) : first().type().equals(type);
    }

    public void process(String type, Runnable action) {
        if (expressesAllele(type)) action.run();
    }

    public boolean isBothDominant() {
        return first.isDominant() && second.isDominant();
    }

    public boolean isBothRecessive() {
        return !first.isDominant() && !second.isDominant();
    }

    public boolean isBothSame() {
        return isBothRecessive() || isBothDominant();
    }

    public static final Codec<AllelePair> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Allele.CODEC.fieldOf("first").forGetter(AllelePair::first),
                    Allele.CODEC.fieldOf("second").forGetter(AllelePair::second)
            ).apply(instance, AllelePair::new)
    );
}