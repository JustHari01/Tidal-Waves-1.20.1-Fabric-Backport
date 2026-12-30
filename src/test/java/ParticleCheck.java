import net.superkat.tidal.ParticleIO;
import net.superkat.tidal.particles.*;
import net.superkat.tidal.particles.old.*;
import net.superkat.tidal.particles.debug.DebugShoreParticle.DebugShoreParticleEffect;
import net.superkat.tidal.particles.debug.DebugWaterParticle.DebugWaterParticleEffect;
import net.superkat.tidal.particles.debug.DebugWaveMovementParticle.DebugWaveMovementParticleEffect;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particle.ParticleEffect;
import com.mojang.serialization.MapCodec;
import com.mojang.brigadier.StringReader;
import io.netty.buffer.Unpooled;
import org.joml.Vector3f;
import java.util.List;

public class ParticleCheck {
    static <T extends ParticleEffect> void verify(T effect, MapCodec<T> map) throws Exception {
        var codec=map.codec();
        String expected=ParticleIO.encode(codec,effect);
        var factory=ParticleIO.factory(codec);
        var buf=new PacketByteBuf(Unpooled.buffer());
        effect.write(buf);
        var copy=factory.read(null,buf);
        if(buf.isReadable() || !expected.equals(ParticleIO.encode(codec,copy))) throw new AssertionError(expected);
        buf.release();
        var reader=new StringReader(" "+expected+" 12");
        if(!expected.equals(ParticleIO.encode(codec,factory.read(null,reader))) || !reader.getRemaining().equals(" 12")) throw new AssertionError(expected);
        System.out.println("PASS "+effect.getClass().getSimpleName());
    }
    public static void main(String[] args) throws Exception {
        var root=java.nio.file.Path.of("src/main/resources/assets/tidal/textures/wave");
        try (var files=java.nio.file.Files.list(root)) {
            for(var png:files.filter(p->p.toString().endsWith(".png")).toList()) {
                var meta=java.nio.file.Path.of(png+".mcmeta");
                var config=net.superkat.tidal.sprite.WaveResourceMetadata.DEFAULT;
                if(java.nio.file.Files.exists(meta)) {
                    var data=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(meta)).getAsJsonObject().get("wave_animation");
                    config=net.superkat.tidal.sprite.WaveResourceMetadata.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,data).getOrThrow(false,m->{});
                }
                var image=javax.imageio.ImageIO.read(png.toFile());
                int frames=image.getHeight()/config.frameHeight();
                if(frames<1 || image.getHeight()%config.frameHeight()!=0) throw new AssertionError(png);
                for(int age=0;age<=200;age++) {
                    int actual=net.superkat.tidal.sprite.TidalSprites.frameIndex(age,160,frames,config.frameTime());
                    int expected=config.frameTime()==0?Math.min(frames-1,age*frames/160):(age/config.frameTime())%frames;
                    if(actual!=expected) throw new AssertionError(png+" "+age);
                }
                System.out.println("PASS "+png.getFileName()+" frames="+frames);
            }
        }
        var color=new Vector3f(.3f,.4f,.8f);
        var angles=List.of(-45f,0f,45f);
        var pos=List.of(new BlockPos(-2,63,10),BlockPos.ORIGIN,new BlockPos(5,62,-6));
        verify(new SprayParticleEffect(-45,1,2),SprayParticleEffect.CODEC);
        verify(new WhiteSprayParticleEffect(0,1,2),WhiteSprayParticleEffect.CODEC);
        verify(new WaveParticleEffect(angles,1,2,pos,200),WaveParticleEffect.CODEC);
        verify(new WhiteWaveParticleEffect(angles,1,2,pos,200),WhiteWaveParticleEffect.CODEC);
        verify(new DebugShoreParticleEffect(color,1),DebugShoreParticleEffect.CODEC);
        verify(new DebugWaterParticleEffect(color,1),DebugWaterParticleEffect.CODEC);
        verify(new DebugWaveMovementParticleEffect(color,1,-12,2,30),DebugWaveMovementParticleEffect.CODEC);
    }
}
