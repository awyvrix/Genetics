package net.awyvrix.genetics.content.inits;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.blocks.bloodTray.BloodTrayBlock;
import net.awyvrix.genetics.content.blocks.centrifuge.CentrifugeBlock;
import net.awyvrix.genetics.content.blocks.cloner.ClonerBlock;
import net.awyvrix.genetics.content.blocks.incubator.IncubatorBlock;
import net.awyvrix.genetics.content.blocks.sequencer.SequencerBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(Genetics.MOD_ID);

    public static final DeferredBlock<Block> CENTRIFUGE = registerBlock("centrifuge",
            () -> new CentrifugeBlock(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL).noOcclusion().strength(0.5f)
            ), false);

    public static final DeferredBlock<Block> INCUBATOR = registerBlock("incubator",
            () -> new IncubatorBlock(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL).noOcclusion().strength(0.5f)
            ), false);

    public static final DeferredBlock<Block> CLONER = registerBlock("cloner",
            () -> new ClonerBlock(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL).noOcclusion().strength(0.5f)
            ), false);

    public static final DeferredBlock<Block> SEQUENCER = registerBlock("sequencer",
            () -> new SequencerBlock(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL).noOcclusion().strength(0.5f)
            ), false);

    public static final DeferredBlock<Block> BLOOD_TRAY = registerBlock("blood_tray",
            () -> new BloodTrayBlock(BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL).noOcclusion().strength(0.5f)
            ), false);

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block, boolean blockItem) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        if (blockItem) registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}