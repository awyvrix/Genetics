package net.awyvrix.genetics.content.inits;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.content.blocks.bloodHolder.BloodHolderBI;
import net.awyvrix.genetics.content.data.ModDataComponents;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.genetics.content.items.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Genetics.MOD_ID);

    public static final DeferredItem<Item> SYRINGE = ITEMS.register("syringe",
            () -> new SyringeItem(new Item.Properties()
                    .stacksTo(1)
                    .component(ModDataComponents.BLOOD_SAMPLE, BloodSample.DEFAULT())
            ));

    public static final DeferredItem<Item> INJECT_SYRINGE = ITEMS.register("inject_syringe",
            () -> new InjectSyringeItem(new Item.Properties()
                    .stacksTo(1)
            ));

    public static final DeferredItem<Item> DNA = ITEMS.register("dna",
            () -> new Item(new Item.Properties()
                    .stacksTo(16)
            ));

    public static final DeferredItem<Item> DNA_MATRIX = ITEMS.register("dna_matrix",
            () -> new MatrixItem(new Item.Properties()
                    .stacksTo(16)
            ));

    public static final DeferredItem<Item> CELL = ITEMS.register("cell",
            () -> new CellItem(new Item.Properties()
                    .stacksTo(16)
            ));

    public static final DeferredItem<BlockItem> BLOOD_HOLDER_ITEM = ITEMS.register("blood_holder",
            () -> new BloodHolderBI(ModBlocks.BLOOD_HOLDER.get(), new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<BlockItem> SEQUENCER_ITEM = ITEMS.register("sequencer",
            () -> new SavableContentBI(ModBlocks.SEQUENCER.get(), new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<BlockItem> CLONER_ITEM = ITEMS.register("cloner",
            () -> new SavableContentBI(ModBlocks.CLONER.get(), new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<BlockItem> INCUBATOR_ITEM = ITEMS.register("incubator",
            () -> new SavableContentBI(ModBlocks.INCUBATOR.get(), new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<BlockItem> CENTRIFUGE_ITEM = ITEMS.register("centrifuge",
            () -> new SavableContentBI(ModBlocks.CENTRIFUGE.get(), new Item.Properties().stacksTo(1))
    );

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}