package net.awyvrix.genetics.content.inits;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.blocks.bloodHolder.BloodHolderBE;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeBE;
import net.awyvrix.genetics.content.blocks.cloner.ClonerBE;
import net.awyvrix.genetics.content.blocks.incubator.IncubatorBE;
import net.awyvrix.genetics.content.blocks.petriDish.PetriBE;
import net.awyvrix.genetics.content.blocks.sequencer.SequencerBE;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Genetics.MOD_ID);

    public static final Supplier<BlockEntityType<PetriBE>> PETRI =
            BLOCK_ENTITIES.register("petri",
                    ()-> BlockEntityType.Builder.of(PetriBE::new, ModBlocks.PETRI_DISH.get()).build(null));

    public static final Supplier<BlockEntityType<CentrifugeBE>> CENTRIFUGE =
            BLOCK_ENTITIES.register("centrifuge",
                    ()-> BlockEntityType.Builder.of(CentrifugeBE::new, ModBlocks.CENTRIFUGE.get()).build(null));

    public static final Supplier<BlockEntityType<ClonerBE>> CLONER =
            BLOCK_ENTITIES.register("cloner",
                    ()-> BlockEntityType.Builder.of(ClonerBE::new, ModBlocks.CLONER.get()).build(null));

    public static final Supplier<BlockEntityType<SequencerBE>> SEQUENCER =
            BLOCK_ENTITIES.register("frame",
                    ()-> BlockEntityType.Builder.of(SequencerBE::new, ModBlocks.SEQUENCER.get()).build(null));

    public static final Supplier<BlockEntityType<IncubatorBE>> INCUBATOR =
            BLOCK_ENTITIES.register("breed_chamber",
                    ()-> BlockEntityType.Builder.of(IncubatorBE::new, ModBlocks.INCUBATOR.get()).build(null));

    public static final Supplier<BlockEntityType<BloodHolderBE>> BLOOD_HOLDER =
            BLOCK_ENTITIES.register("blood_holder",
                    ()-> BlockEntityType.Builder.of(BloodHolderBE::new, ModBlocks.BLOOD_HOLDER.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}