package net.superkat.tidal.particles;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.superkat.tidal.TidalParticles;

public class SprayParticleEffect implements ParticleEffect {

    protected static <T extends SprayParticleEffect> MapCodec<T> createCodec(Function3<Float, Float, Float, T> particle) {
        return RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                        Codec.FLOAT.fieldOf("yaw").forGetter(SprayParticleEffect::getYaw),
                        Codec.FLOAT.fieldOf("intensity").forGetter(SprayParticleEffect::getIntensity),
                        Codec.FLOAT.fieldOf("scale").forGetter(SprayParticleEffect::getScale)
                ).apply(instance, particle)
        );
    }


    @Override public void write(net.minecraft.network.PacketByteBuf buf) {
            buf.writeString(net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this));
        }
        @Override public String asString() {
            return net.minecraft.registry.Registries.PARTICLE_TYPE.getId(getType())+" "+net.superkat.tidal.ParticleIO.encode(CODEC.codec(),this);
        }
        public static final MapCodec<SprayParticleEffect> CODEC = createCodec(SprayParticleEffect::new);

    protected final float yaw;
    protected final float intensity;
    protected final float scale;

    public SprayParticleEffect(float yaw, float intensity, float scale) {
        this.yaw = yaw;
        this.intensity = intensity;
        this.scale = scale;
    }
    public float getYaw() {
        return yaw;
    }

    public float getIntensity() {
        return intensity;
    }

    public float getScale() {
        return scale;
    }

    @Override
    public ParticleType<?> getType() {
        return TidalParticles.SPRAY_PARTICLE;
    }
}
