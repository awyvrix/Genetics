package net.awyvrix.genetics.data.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * @param gene
 * @param state current state of Gene
 *              <p>0 = Calls inject</p>
 *              <p>1 = Calls tick</p>
 *              <p>2 = Calls remove</p>
 */
public record GeneEntry(GeneValue gene, GeneState state) {
    public static final Codec<GeneEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    GeneValue.CODEC.fieldOf("gene").forGetter(GeneEntry::gene),
                    GeneState.CODEC.fieldOf("state").forGetter(GeneEntry::state)
            ).apply(instance, GeneEntry::new)
    );
}