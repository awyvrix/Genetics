package net.awyvrix.immersive.networking;

import io.netty.handler.codec.DecoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

import static net.awyvrix.genetics.Genetics.MOD_ID;

public record SyncPayload(BlockPos pos, List<Entry> entries) implements CustomPacketPayload {
    public static final Type<SyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "sync_data")
    );

    private static final int MAX_ENTRIES = 256;
    private static final int MAX_ENTRY_SIZE = 1 << 20;

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> STREAM_CODEC =
            StreamCodec.of(SyncPayload::write, SyncPayload::read);

    public SyncPayload {
        entries = List.copyOf(entries);
    }

    private static void write(RegistryFriendlyByteBuf buf, SyncPayload payload) {
        buf.writeBlockPos(payload.pos);
        buf.writeVarInt(payload.entries.size());

        for (Entry entry : payload.entries) {
            buf.writeResourceLocation(entry.id);

            if (entry.data.length > MAX_ENTRY_SIZE) throw new IllegalArgumentException("Sync entry exceeds maximum size: " + entry.id);
            buf.writeByteArray(entry.data);
        }
    }

    private static SyncPayload read(RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        int size = buf.readVarInt();

        if (size < 0 || size > MAX_ENTRIES) throw new DecoderException("Invalid sync entry count: " + size);
        List<Entry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ResourceLocation id = buf.readResourceLocation();
            entries.add(new Entry(id, buf.readByteArray(MAX_ENTRY_SIZE)));
        }

        return new SyncPayload(pos, entries);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public record Entry(ResourceLocation id, byte[] data) {
        public Entry {
            data = data.clone();
        }
    }
}