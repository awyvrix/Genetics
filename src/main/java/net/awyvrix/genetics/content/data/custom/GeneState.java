package net.awyvrix.genetics.content.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record GeneState(GeneValue gene, Boolean applied) {
    public static final Codec<GeneState> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    GeneValue.CODEC.fieldOf("gene").forGetter(GeneState::gene),
                    Codec.BOOL.fieldOf("applied").forGetter(GeneState::applied)
            ).apply(instance, GeneState::new)
    );
}