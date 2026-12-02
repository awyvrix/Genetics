package net.awyvrix.genetics;

import net.neoforged.neoforge.common.ModConfigSpec;

public class GeneticsConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue INJECT_TO_OTHER_PLAYERS = BUILDER
            .comment("Can inject Genes to other Players")
            .define("enableOtherPlayerInjecting", false);

    public static final ModConfigSpec SPEC = BUILDER.build();
}