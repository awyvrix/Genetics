package net.awyvrix.genetics.content.events;

import net.awyvrix.genetics.Genetics;
import net.awyvrix.genetics.data.ModDataAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Genetics.MOD_ID)
public class PlayerCloneHandler {

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.setData(ModDataAttachments.GENETICS_DATA, player.getData(ModDataAttachments.GENETICS_DATA).resetGenes());
        }
    }
}