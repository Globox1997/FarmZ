package net.farmz.init;

import net.farmz.FarmMain;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.function.BiConsumer;

public class SoundInit {

    public static SoundEvent WATERING_CAN = create("watering_can");

    public static SoundEvent BEETHUUT_IDLE_EVENT = create("beethuut_idle");
    public static SoundEvent BEETHUUT_HURT_EVENT = create("beethuut_hurt");
    public static SoundEvent BEETHUUT_DEATH_EVENT = create("beethuut_death");

    public static SoundEvent SPRINKLER_EVENT = create("sprinkler");

    private static SoundEvent create(String id) {
        return SoundEvent.createVariableRangeEvent(FarmMain.identifierOf(id));
    }

    public static void register(BiConsumer<Identifier, SoundEvent> registrar) {
        for (SoundEvent soundEvent : new SoundEvent[]{WATERING_CAN, BEETHUUT_IDLE_EVENT, BEETHUUT_HURT_EVENT, BEETHUUT_DEATH_EVENT, SPRINKLER_EVENT}) {
            registrar.accept(soundEvent.location(), soundEvent);
        }
    }
}
