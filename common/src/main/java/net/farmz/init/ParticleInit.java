package net.farmz.init;

import net.farmz.FarmMain;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;

import java.util.function.BiConsumer;

public class ParticleInit {

    public static SimpleParticleType SPRINKLER_PARTICLE;

    public static void register(BiConsumer<Identifier, ParticleType<?>> registrar) {
        SPRINKLER_PARTICLE = new SimpleParticleType(false) {
        };
        registrar.accept(FarmMain.identifierOf("sprinkler"), SPRINKLER_PARTICLE);
    }
}
