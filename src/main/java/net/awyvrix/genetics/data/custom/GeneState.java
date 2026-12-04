package net.awyvrix.genetics.data.custom;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum GeneState implements StringRepresentable {
    PENDING(),
    ACTIVE(),
    REMOVING();

    public static final Codec<GeneState> CODEC = StringRepresentable.fromEnum(GeneState::values);

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}