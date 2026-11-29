package net.awyvrix.genetics;

import com.mojang.logging.LogUtils;
<<<<<<< Updated upstream
=======
import net.awyvrix.genetics.client.particles.ModParticles;
import net.awyvrix.genetics.content.ModCreativeTabs;
>>>>>>> Stashed changes
import net.awyvrix.genetics.content.commands.ModCommands;
import net.awyvrix.genetics.content.data.ModDataAttachments;
import net.awyvrix.genetics.content.data.ModDataComponents;
import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.content.events.GenesRegistryModifyEvent;
import net.awyvrix.genetics.content.inits.*;
import net.awyvrix.genetics.registry.GenesManager;
import net.awyvrix.genetics.registry.GenesRegistry;
import net.awyvrix.genetics.registry.MergeRegistry;
import net.awyvrix.immersive.management.SyncManager;
import net.awyvrix.immersive.networking.NetworkHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(Genetics.MOD_ID)
public class Genetics {
    public static final String MOD_ID = "genetics";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final GenesManager genesManager = new GenesManager();
    public static final MergeRegistry mergeRegistry = new MergeRegistry();
    public static final GenesRegistry genesRegistry = new GenesRegistry();

    public Genetics(IEventBus modEventBus, ModContainer modContainer) {
<<<<<<< Updated upstream
        modEventBus.addListener(this::commonSetup);

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
=======
        ModCreativeTabs.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModParticles.register(modEventBus);
        ModGenes.registerVanilla();

        modEventBus.addListener(NetworkHandler::register);
        NeoForge.EVENT_BUS.addListener(SyncManager::onChunkSent);

>>>>>>> Stashed changes
        ModDataComponents.COMPONENTS.register(modEventBus);
        ModDataAttachments.ATTACHMENTS.register(modEventBus);

        NeoForge.EVENT_BUS.register(ModCommands.class);
        EventsInit.register(NeoForge.EVENT_BUS);

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::modifyModGenes);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        NeoForge.EVENT_BUS.post(new GenesRegistryModifyEvent(genesRegistry, mergeRegistry));
        mergeRegistry.lock();
        genesRegistry.lock();
    }

    private void modifyModGenes(GenesRegistryModifyEvent event) {
        event.removeGeneType(GeneType.METABOLISM);
    }
}