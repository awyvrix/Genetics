package net.awyvrix.genetics.content.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Allele(String type, boolean isDominant) {
    public static final Codec<Allele> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("type").forGetter(Allele::type),
                    Codec.BOOL.fieldOf("isDominant").forGetter(Allele::isDominant)
            ).apply(instance, Allele::new)
    );
}