package net.awyvrix.genetics.registry;

import net.awyvrix.genetics.data.custom.GeneType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

public final class DropRegistry {
    private static final Map<EntityType<?>, Set<GeneType>> GENES = new HashMap<>();

    static {
        // Natural
        register(EntityType.RABBIT, GeneType.JUMP_BOOST, GeneType.SPEED);
        register(EntityType.HORSE, GeneType.SPEED, GeneType.JUMP_BOOST);
        register(EntityType.DONKEY, GeneType.STRENGTH);
        register(EntityType.MULE, GeneType.STRENGTH, GeneType.SPEED);
        register(EntityType.CAMEL, GeneType.SPEED, GeneType.STRENGTH);
        register(EntityType.GOAT, GeneType.JUMP_BOOST, GeneType.SPEED);
        register(EntityType.FROG, GeneType.JUMP_BOOST);
        register(EntityType.BAT, GeneType.NIGHT_VISION);
        register(EntityType.PARROT, GeneType.NIGHT_VISION);
        register(EntityType.BEE, GeneType.SPEED);
        register(EntityType.CHICKEN, GeneType.SPEED);
        register(EntityType.OCELOT, GeneType.SPEED, GeneType.NIGHT_VISION);
        register(EntityType.CAT, GeneType.SPEED, GeneType.NIGHT_VISION, GeneType.CAT);
        register(EntityType.FOX, GeneType.SPEED, GeneType.NIGHT_VISION, GeneType.FOX);
        register(EntityType.WOLF, GeneType.SPEED, GeneType.STRENGTH);
        register(EntityType.POLAR_BEAR, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.PANDA, GeneType.STRENGTH);
        register(EntityType.IRON_GOLEM, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.ARMADILLO, GeneType.RESISTANCE);
        register(EntityType.TURTLE, GeneType.RESISTANCE, GeneType.WATER_BREATHING);
        register(EntityType.HOGLIN, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.ZOGLIN, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.RAVAGER, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.WARDEN, GeneType.STRENGTH, GeneType.RESISTANCE, GeneType.NIGHT_VISION);
        register(EntityType.WITHER_SKELETON, GeneType.WITHER_RESISTANCE, GeneType.STRENGTH);

        // Regeneration and survival
        register(EntityType.AXOLOTL, GeneType.REGENERATION, GeneType.WATER_BREATHING);
        register(EntityType.TADPOLE, GeneType.WATER_BREATHING);
        register(EntityType.PIG, GeneType.SATURATION);
        register(EntityType.COW, GeneType.SATURATION);
        register(EntityType.MOOSHROOM, GeneType.SATURATION, GeneType.REGENERATION);
        register(EntityType.SHEEP, GeneType.SATURATION);
        register(EntityType.GOAT, GeneType.SATURATION);
        register(EntityType.STRIDER, GeneType.FIRE_RESISTANCE);
        register(EntityType.BLAZE, GeneType.FIRE_RESISTANCE);
        register(EntityType.MAGMA_CUBE, GeneType.FIRE_RESISTANCE, GeneType.RESISTANCE);
        register(EntityType.GHAST, GeneType.FIRE_RESISTANCE);
        register(EntityType.PHANTOM, GeneType.NIGHT_VISION);
        register(EntityType.ENDER_DRAGON, GeneType.DRAGON, GeneType.FIRE_RESISTANCE);
        register(EntityType.WITHER, GeneType.WITHER, GeneType.WITHER_RESISTANCE);

        // Botanical
        //register(EntityType.PIG, GeneType.METABOLISM);
        //register(EntityType.COW, GeneType.METABOLISM);
        //register(EntityType.SHEEP, GeneType.METABOLISM);
        //register(EntityType.RABBIT, GeneType.METABOLISM);
        //register(EntityType.HOGLIN, GeneType.METABOLISM);
        //register(EntityType.PANDA, GeneType.METABOLISM);

        // Aquatic
        register(EntityType.DOLPHIN, GeneType.SPEED, GeneType.WATER_BREATHING, GeneType.DOLPHINS_GRACE);
        register(EntityType.GUARDIAN, GeneType.WATER_BREATHING, GeneType.WATER_SPEED, GeneType.CONDUIT_POWER);
        register(EntityType.ELDER_GUARDIAN, GeneType.WATER_BREATHING, GeneType.WATER_SPEED, GeneType.CONDUIT_POWER, GeneType.RESISTANCE);
        register(EntityType.SALMON, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        register(EntityType.COD, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        register(EntityType.TROPICAL_FISH, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        register(EntityType.PUFFERFISH, GeneType.WATER_BREATHING, GeneType.WATER_SPEED, GeneType.RESISTANCE);
        register(EntityType.SQUID, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        register(EntityType.GLOW_SQUID, GeneType.WATER_BREATHING, GeneType.WATER_SPEED, GeneType.NIGHT_VISION);
        register(EntityType.DROWNED, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        register(EntityType.GUARDIAN, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        register(EntityType.TURTLE, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        register(EntityType.POLAR_BEAR, GeneType.WATER_BREATHING);

        // Hybrid
        register(EntityType.ZOMBIE, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.HUSK, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.DROWNED, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.SKELETON, GeneType.SPEED);
        register(EntityType.STRAY, GeneType.RESISTANCE);
        register(EntityType.SPIDER, GeneType.SPEED, GeneType.JUMP_BOOST);
        register(EntityType.CAVE_SPIDER, GeneType.SPEED, GeneType.JUMP_BOOST);
        register(EntityType.CREEPER, GeneType.EXPLOSION_RESISTANCE);
        register(EntityType.ENDERMAN, GeneType.SPEED, GeneType.STRENGTH);
        register(EntityType.ENDERMITE, GeneType.SPEED);
        register(EntityType.SILVERFISH, GeneType.SPEED);
        register(EntityType.SLIME, GeneType.RESISTANCE, GeneType.JUMP_BOOST);
        register(EntityType.VEX, GeneType.SPEED);
        register(EntityType.VINDICATOR, GeneType.STRENGTH);
        register(EntityType.PILLAGER, GeneType.SPEED);
        register(EntityType.WITCH, GeneType.REGENERATION);
        register(EntityType.BREEZE, GeneType.SPEED);
        register(EntityType.BOGGED, GeneType.RESISTANCE);
        register(EntityType.SHULKER, GeneType.RESISTANCE);
        register(EntityType.PIGLIN, GeneType.STRENGTH);
        register(EntityType.PIGLIN_BRUTE, GeneType.STRENGTH, GeneType.RESISTANCE);
        register(EntityType.ZOMBIFIED_PIGLIN, GeneType.STRENGTH, GeneType.FIRE_RESISTANCE);
        register(EntityType.WITHER, GeneType.WITHER_RESISTANCE);

        // Xenogene
        register(EntityType.ENDER_DRAGON, GeneType.DRAGON);
        register(EntityType.WITHER, GeneType.WITHER);
        register(EntityType.CAT, GeneType.CAT);
        register(EntityType.FOX, GeneType.FOX);

        // Parasite
        // We will back here later)
    }

    public static void register(EntityType<?> entity, GeneType... types) {
        Set<GeneType> genes = new HashSet<>(Arrays.asList(types));

        if (GENES.containsKey(entity)) genes.addAll(GENES.get(entity));
        GENES.put(entity, genes);
    }

    public static Set<GeneType> get(LivingEntity entity) {
        if (entity == null || !GENES.containsKey(entity.getType())) return Set.of();
        return GENES.get(entity.getType());
    }

    public static Map<EntityType<?>, Set<GeneType>> map() {
        return GENES;
    }
}