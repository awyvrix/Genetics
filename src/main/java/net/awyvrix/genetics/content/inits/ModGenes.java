package net.awyvrix.genetics.content.inits;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.geneEffects.*;
import net.awyvrix.genetics.registry.GenesRegistry;
import net.awyvrix.genetics.registry.MergeRegistry;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public final class ModGenes {
    private static final GenesRegistry genesRegistry = Genetics.genesRegistry;
    private static final MergeRegistry mergeRegistry = Genetics.mergeRegistry;

    public static void registerVanilla() {
        genesRegistry.register(GeneType.SPEED, new Speed());
        genesRegistry.register(GeneType.STRENGTH, new Strength());
        genesRegistry.register(GeneType.REGENERATION, new Regeneration());
        genesRegistry.register(GeneType.FIRE_RESISTANCE, new FireResistance(), ViewportEvent.RenderFog.class, RenderGuiLayerEvent.Pre.class);
        genesRegistry.register(GeneType.NIGHT_VISION, new NightVision());
        genesRegistry.register(GeneType.HASTE, new Haste());
        genesRegistry.register(GeneType.RESISTANCE, new Resistance());
        genesRegistry.register(GeneType.SATURATION, new Saturation(), LivingEntityUseItemEvent.Finish.class);
        genesRegistry.register(GeneType.WATER_BREATHING, new WaterBreathing());
        genesRegistry.register(GeneType.WITHER_RESISTANCE, new WitherResistance(), LivingIncomingDamageEvent.class);
        genesRegistry.register(GeneType.EXPLOSION_RESISTANCE, new ExplosionResistance(), LivingIncomingDamageEvent.class);
        genesRegistry.register(GeneType.WATER_SPEED, new WaterSpeed());
        genesRegistry.register(GeneType.JUMP_BOOST, new JumpBoost());
        genesRegistry.register(GeneType.FLY, new Fly());
        genesRegistry.register(GeneType.SLOW_FALLING, new SlowFalling());
//        genesRegistry.register(GeneType.ABSORPTION, new Absorption());
        genesRegistry.register(GeneType.CONDUIT_POWER, new ConduitPower());
        genesRegistry.register(GeneType.DOLPHINS_GRACE, new DolphinGrace());
        genesRegistry.register(GeneType.CAT, new Cat());
        genesRegistry.register(GeneType.FOX, new Fox());
        genesRegistry.register(GeneType.ASTRACHID, new Astrachid(), LivingFallEvent.class);
        genesRegistry.register(GeneType.ANTHRO, new Anthro(), LivingFallEvent.class, LivingDamageEvent.Post.class);
//        genesRegistry.register(GeneType.DRAGON, new Dragon());
//        genesRegistry.register(GeneType.WITHER, new Wither());

        mergeRegistry.register(GeneType.HASTE, GeneType.SPEED, GeneType.STRENGTH);
        mergeRegistry.register(GeneType.JUMP_BOOST, GeneType.SPEED, GeneType.SLOW_FALLING);
        mergeRegistry.register(GeneType.FLY, GeneType.SLOW_FALLING, GeneType.SPEED, GeneType.WITHER, GeneType.DRAGON);
        mergeRegistry.register(GeneType.REGENERATION, GeneType.SATURATION, GeneType.RESISTANCE);
        mergeRegistry.register(GeneType.ABSORPTION, GeneType.STRENGTH, GeneType.RESISTANCE);
        mergeRegistry.register(GeneType.CONDUIT_POWER, GeneType.WATER_BREATHING, GeneType.WATER_SPEED);
        mergeRegistry.register(GeneType.DOLPHINS_GRACE, GeneType.WATER_SPEED, GeneType.SPEED);
        mergeRegistry.register(GeneType.RESISTANCE, GeneType.STRENGTH, GeneType.FIRE_RESISTANCE);
        mergeRegistry.register(GeneType.WITHER_RESISTANCE, GeneType.WITHER, GeneType.RESISTANCE);
        mergeRegistry.register(GeneType.ANTHRO, GeneType.CAT, GeneType.FOX, GeneType.ASTRACHID);
    }
}
