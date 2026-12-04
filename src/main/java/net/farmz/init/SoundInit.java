package net.farmz.init;

import net.farmz.FarmMain;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class SoundInit {

    public static SoundEvent WATERING_CAN = register("watering_can");

    public static SoundEvent BEETHUUT_IDLE_EVENT = register("beethuut_idle");
    public static SoundEvent BEETHUUT_HURT_EVENT = register("beethuut_hurt");
    public static SoundEvent BEETHUUT_DEATH_EVENT = register("beethuut_death");

    public static SoundEvent SPRINKLER_EVENT = register("sprinkler");

    private static SoundEvent register(String id) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, FarmMain.identifierOf(id), SoundEvent.createVariableRangeEvent(FarmMain.identifierOf(id)));
    }

    public static void init() {

    }
}
