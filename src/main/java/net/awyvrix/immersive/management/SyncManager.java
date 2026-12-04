package net.awyvrix.immersive.management;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.awyvrix.immersive.core.ImmersiveLayout;
import net.awyvrix.immersive.core.ImmersiveLayoutProvider;
import net.awyvrix.immersive.networking.SyncPayload;
import net.awyvrix.immersive.storage.SyncableData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

import static net.awyvrix.genetics.Genetics.LOGGER;

public final class SyncManager {
    public static void syncDirty(BlockEntity be) {
        if (!(be.getLevel() instanceof ServerLevel level)) return;
        if (!(be instanceof ImmersiveLayoutProvider provider)) return;
        ImmersiveLayout layout = provider.layout();
        List<SyncPayload.Entry> entries = new ArrayList<>();
        List<SyncableData<?>> changed = new ArrayList<>();

        for (SyncableData<?> data : layout.syncableData().values()) {
            if (!data.isDirty()) continue;

            try {
                entries.add(new SyncPayload.Entry(data.id(), encode(data, level.registryAccess())));
                changed.add(data);
            } catch (Exception e) {
                LOGGER.error("Failed to encode sync data {}", data.id(), e);
            }
        }

        if (entries.isEmpty()) return;
        PacketDistributor.sendToPlayersTrackingChunk(
                level, new ChunkPos(be.getBlockPos()),
                new SyncPayload(be.getBlockPos(), entries)
        );

        changed.forEach(SyncableData::clearDirty);
    }

    public static void syncFull(BlockEntity be, ServerPlayer player) {
        if (!(be.getLevel() instanceof ServerLevel level)) return;
        if (!(be instanceof ImmersiveLayoutProvider provider)) return;
        List<SyncPayload.Entry> entries = new ArrayList<>();

        for (SyncableData<?> data : provider.layout().syncableData().values()) {
            try {
                entries.add(new SyncPayload.Entry(data.id(), encode(data, level.registryAccess())));
            } catch (Exception e) {
                LOGGER.error("Failed to encode full sync data {}", data.id(), e);
            }
        }

        if (!entries.isEmpty())
            PacketDistributor.sendToPlayer(player, new SyncPayload(be.getBlockPos(), entries));
    }

    private static <T> byte[] encode(SyncableData<T> data, RegistryAccess registries) {
        ByteBuf raw = Unpooled.buffer();
        try {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(raw, registries);
            data.streamCodec().encode(buffer, data.get());
            return ByteBufUtil.getBytes(raw, 0, raw.readableBytes());
        } finally {
            raw.release();
        }
    }

    public static void apply(SyncPayload payload, Player player) {
        Level level = player.level();
        BlockPos pos = payload.pos();

        if (!level.hasChunkAt(pos)) return;
        BlockEntity be = level.getBlockEntity(pos);

        if (!(be instanceof ImmersiveLayoutProvider provider)) return;
        ImmersiveLayout layout = provider.layout();

        for (SyncPayload.Entry entry : payload.entries()) {
            SyncableData<?> data = layout.syncableData().get(entry.id());
            if (data == null) {
                LOGGER.warn("Unknown sync data ID {} at {}", entry.id(), pos);
                continue;
            }

            try {
                decodeAndApply(data, entry.data(), level.registryAccess());
            } catch (Exception e) {
                LOGGER.error("Failed to decode sync data {} at {}", entry.id(), pos, e);
            }
        }
    }

    private static <T> void decodeAndApply(SyncableData<T> data, byte[] bytes, RegistryAccess registries) {
        ByteBuf raw = Unpooled.wrappedBuffer(bytes);
        try {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(raw, registries);
            T value = data.streamCodec().decode(buffer);
            if (buffer.isReadable())
                throw new IllegalStateException("Unread bytes after decoding " + data.id());
            data.applySync(value);
        } finally {
            raw.release();
        }
    }

    public static void onChunkSent(ChunkWatchEvent.Sent event) {
        for (BlockEntity be : event.getChunk().getBlockEntities().values()) {
            if (be instanceof ImmersiveLayoutProvider) syncFull(be, event.getPlayer());
        }
    }
}