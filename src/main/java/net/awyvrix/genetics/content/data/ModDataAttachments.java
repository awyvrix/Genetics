package net.awyvrix.genetics.content.data;

import net.awyvrix.genetics.content.data.custom.GeneticsData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.function.Supplier;

import static net.awyvrix.genetics.Genetics.MOD_ID;

public class ModDataAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD_ID);
    public static final Supplier<AttachmentType<GeneticsData>> GENETICS_DATA =
            ATTACHMENTS.register(
                    "dna_data",
                    () -> AttachmentType.builder(() -> new GeneticsData(new HashMap<>()))
                            .serialize(GeneticsData.CODEC)
                            .copyOnDeath()
                            .build()
            );
}