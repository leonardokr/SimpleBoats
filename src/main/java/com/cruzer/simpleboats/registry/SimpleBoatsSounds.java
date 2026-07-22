package com.cruzer.simpleboats.registry;

import com.cruzer.simpleboats.SimpleBoats;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class SimpleBoatsSounds
{
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, SimpleBoats.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BOAT_MOTOR = register("boat.motor");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOAT_MOTOR_START = register("boat.motor.start");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOAT_SAIL = register("boat.sail.ambient");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(SimpleBoats.MOD_ID, id)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
