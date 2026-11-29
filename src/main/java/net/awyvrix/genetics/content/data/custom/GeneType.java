package net.awyvrix.genetics.content.data.custom;

import com.mojang.serialization.Codec;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum GeneType {
    FILLED,

    // Natural
    SPEED,
    STRENGTH,
    REGENERATION,
    FIRE_RESISTANCE,
    NIGHT_VISION,
    WATER_BREATHING,
    WATER_SPEED,
    JUMP_BOOST,
    SLOW_FALLING,
    EXPLOSION_RESISTANCE,
    //KNOCKBACK_RESISTANCE,
    //POISON_RESISTANCE,

    // Botanical
    SATURATION,
    //COLD_RESISTANCE,
    //HEAT_RESISTANCE,
    //METABOLISM,
    //WATER_EFFICIENCY,
    //PHOTOSYNTHESIS,

    // Hybrid
    HASTE,
    RESISTANCE,
    ABSORPTION,
    CONDUIT_POWER,
    DOLPHINS_GRACE,
    WITHER_RESISTANCE,
    //THERMAL_ADAPTATION,
    //NUTRIENT_EFFICIENCY,
    //MOBILITY,
    //IMPACT,
    FLY,

    // Xenogene
    CAT, FOX, DRAGON, WITHER,

    // Parasite
    ASTRACHID,

    // Special
    ANTHRO;

    public final Set<String> allowedAlleles;

    GeneType(Set<String> allowedAlleles) {
        this.allowedAlleles = allowedAlleles;
    }

    GeneType() {
        this.allowedAlleles = Set.of();
    }

    public String getSerializedName() {
        return Arrays.stream(this.name().split("_"))
                .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    public String getLowerCaseName() {
        return this.name().toLowerCase();
    }

    public static final Codec<GeneType> CODEC = Codec.STRING.xmap(GeneType::valueOf, GeneType::name);
}