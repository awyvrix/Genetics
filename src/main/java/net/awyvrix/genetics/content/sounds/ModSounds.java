package net.awyvrix.genetics.content.sounds;

import net.awyvrix.genetics.Genetics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Genetics.MOD_ID);

    public static final Supplier<SoundEvent> CLICK = registerSoundEvent("ui.click");
    public static final Supplier<SoundEvent> ENTER = registerSoundEvent("ui.enter");
    public static final Supplier<SoundEvent> FAIL = registerSoundEvent("ui.fail");
    public static final Supplier<SoundEvent> SUCCESS = registerSoundEvent("ui.success");
    public static final Supplier<SoundEvent> REJECT = registerSoundEvent("ui.reject");
    public static final Supplier<SoundEvent> REJECT_LETHAL = registerSoundEvent("ui.reject_lethal");

    private static Supplier<SoundEvent> registerSoundEvent(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Genetics.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}