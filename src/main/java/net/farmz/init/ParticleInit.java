package net.farmz.init;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.farmz.FarmMain;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class ParticleInit {

    public static final SimpleParticleType SPRINKLER_PARTICLE = Registry.register(BuiltInRegistries.PARTICLE_TYPE, FarmMain.identifierOf("sprinkler"), FabricParticleTypes.simple());

    public static void init() {
    }
}
