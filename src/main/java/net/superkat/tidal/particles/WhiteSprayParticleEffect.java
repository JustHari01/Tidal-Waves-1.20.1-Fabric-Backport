package net.superkat.tidal.particles;

import com.mojang.serialization.MapCodec;
import net.minecraft.particle.ParticleType;
import net.superkat.tidal.TidalParticles;

public class WhiteSprayParticleEffect extends SprayParticleEffect {
    public WhiteSprayParticleEffect(float yaw, float intensity, float scale) {
        super(yaw, intensity, scale);
    }

    @Override public void write(net.minecraft.network.PacketByteBuf buf) {
            buf.writeString(net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this));
        }
        @Override public String asString() {
            return net.minecraft.registry.Registries.PARTICLE_TYPE.getId(getType())+" "+net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this);
        }
        public static final MapCodec<WhiteSprayParticleEffect> CODEC = createCodec(WhiteSprayParticleEffect::new);

    @Override
    public ParticleType<?> getType() {
        return TidalParticles.WHITE_SPRAY_PARTICLE;
    }
}
