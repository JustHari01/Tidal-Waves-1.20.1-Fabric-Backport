package net.superkat.tidal.particles.old;

import com.mojang.serialization.MapCodec;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.superkat.tidal.TidalParticles;

import java.util.List;

public class WaveParticleEffect extends AbstractWaveParticleEffect {

    @Override public void write(net.minecraft.network.PacketByteBuf buf) {
            buf.writeString(net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this));
        }
        @Override public String asString() {
            return net.minecraft.registry.Registries.PARTICLE_TYPE.getId(getType())+" "+net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this);
        }
        public static final MapCodec<WaveParticleEffect> CODEC = createCodec(WaveParticleEffect::new);


//    public WaveParticleEffect(float yaw, float speed, float scale, int width, int lifetime) {
    public WaveParticleEffect(List<Float> yaw, float speed, float scale, List<BlockPos> pos, int lifetime) {
//        super(yaw, speed, scale, width, lifetime);
        super(yaw, speed, scale, pos, lifetime);
    }

    public WaveParticleEffect(AbstractWaveParticleEffect params) {
        super(params);
    }

    @Override
    public ParticleType<?> getType() {
        return TidalParticles.WAVE_PARTICLE;
    }
}
