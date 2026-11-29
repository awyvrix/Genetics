package net.awyvrix.genetics.registry;

import net.awyvrix.genetics.content.data.custom.GeneType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

public final class DropRegistry {
    private static final Map<EntityType<?>, Set<GeneType>> GENES = new HashMap<>();

    static {
        register(EntityType.RABBIT, GeneType.JUMP_BOOST, GeneType.SPEED);
        register(EntityType.BLAZE, GeneType.FIRE_RESISTANCE);
        register(EntityType.IRON_GOLEM, GeneType.STRENGTH);
        register(EntityType.ARMADILLO, GeneType.RESISTANCE);
        register(EntityType.AXOLOTL, GeneType.REGENERATION);
        register(EntityType.PIG, GeneType.SATURATION);
        register(EntityType.BAT, GeneType.NIGHT_VISION);
        register(EntityType.DOLPHIN, GeneType.SPEED);
        register(EntityType.CREEPER, GeneType.EXPLOSION_RESISTANCE);
        register(EntityType.GUARDIAN, GeneType.WATER_SPEED);
        register(EntityType.SALMON, GeneType.WATER_BREATHING);
        register(EntityType.ENDER_DRAGON, GeneType.DRAGON);
        register(EntityType.WITHER, GeneType.WITHER);
        register(EntityType.CAT, GeneType.CAT);
        register(EntityType.FOX, GeneType.FOX);
    }

    public static void register(EntityType<?> entity, GeneType... types) {
        Set<GeneType> genes = new HashSet<>(Arrays.asList(types));

        if (GENES.containsKey(entity)) genes.addAll(GENES.get(entity));
        GENES.put(entity, genes);
    }

    public static Set<GeneType> get(LivingEntity entity) {
        return GENES.get(entity.getType());
    }
}