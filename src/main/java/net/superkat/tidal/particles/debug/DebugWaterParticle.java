package net.superkat.tidal.particles.debug;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.AbstractDustParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.dynamic.Codecs;
import net.superkat.tidal.TidalParticles;
import org.joml.Vector3f;

public class DebugWaterParticle extends DebugAbstractColoredParticle<DebugWaterParticle.DebugWaterParticleEffect> {

    public DebugWaterParticle(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, DebugWaterParticleEffect parameters, SpriteProvider spriteProvider) {
        super(world, x, y, z, velocityX, velocityY, velocityZ, parameters, spriteProvider);
        this.red = this.darken(parameters.color.x(), 1);
        this.green = this.darken(parameters.color.y(), 1);
        this.blue = this.darken(parameters.color.z(), 1);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<DebugWaterParticleEffect> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        public Particle createParticle(DebugWaterParticleEffect dustParticleEffect, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i) {
            return new DebugWaterParticle(clientWorld, d, e, f, g, h, i, dustParticleEffect, this.spriteProvider);
        }
    }

    public static class DebugWaterParticleEffect extends AbstractDustParticleEffect {
        @Override public void write(net.minecraft.network.PacketByteBuf buf) {
            buf.writeString(net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this));
        }
        @Override public String asString() {
            return net.minecraft.registry.Registries.PARTICLE_TYPE.getId(getType())+" "+net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this);
        }
        public static final MapCodec<DebugWaterParticleEffect> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Codecs.VECTOR_3F.fieldOf("color").forGetter(effect -> effect.color), com.mojang.serialization.Codec.FLOAT.fieldOf("scale").forGetter(AbstractDustParticleEffect::getScale)
                        )
                        .apply(instance, DebugWaterParticleEffect::new)
        );
        private final Vector3f color;

        public DebugWaterParticleEffect(Vector3f color, float scale) {
            super(color, scale);
            this.color = color;
        }

        @Override
        public ParticleType<DebugWaterParticleEffect> getType() {
            return TidalParticles.DEBUG_WATERBODY_PARTICLE;
        }
    }

}
