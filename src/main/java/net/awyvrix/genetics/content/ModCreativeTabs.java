package net.awyvrix.genetics.content;

import net.awyvrix.genetics.content.inits.ModBlocks;
import net.awyvrix.genetics.content.inits.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.awyvrix.genetics.Genetics.MOD_ID;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GENETICS_TAB =
            CREATIVE_MODE_TABS.register("genetics_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MOD_ID + ".genetics_tab"))
                    .icon(() -> new ItemStack(ModItems.DNA_MATRIX.get()))

                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.INCUBATOR.get());
                        output.accept(ModBlocks.CENTRIFUGE.get());
                        output.accept(ModBlocks.SEQUENCER.get());
                        output.accept(ModBlocks.CLONER.get());
                        output.accept(ModBlocks.BLOOD_HOLDER.get());
                        output.accept(ModBlocks.PETRI_DISH.get());
                        output.accept(ModItems.CELL.get());
                        output.accept(ModItems.DNA_MATRIX.get());
                        output.accept(ModItems.SYRINGE.get());
                        output.accept(ModItems.INJECT_SYRINGE.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}