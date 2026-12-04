package net.farmz.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class SprinklerParticle extends TextureSheetParticle {

    public SprinklerParticle(ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, SpriteSet p) {
        super(clientWorld, d, e, f, g, h, i);
        this.pickSprite(p);
        this.hasPhysics = true;
        this.gravity = 0.7F;
        this.xd *= 5.5F;
        this.yd *= 1.2F;
        this.zd *= 5.5F;

        this.lifetime = (int) (8.0f / (this.random.nextFloat() * 0.9f + 0.1f));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    public record DefaultFactory(SpriteSet provider) implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
            return new SprinklerParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.provider);
        }
    }
}
