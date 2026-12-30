package net.superkat.tidal;

import com.google.gson.JsonParser;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

public final class ParticleIO {
    public static <T> String encode(Codec<T> codec,T value) {
        return codec.encodeStart(JsonOps.INSTANCE,value).getOrThrow(false,s->{}).toString();
    }
    public static <T extends ParticleEffect> ParticleEffect.Factory<T> factory(Codec<T> codec) {
        return new ParticleEffect.Factory<>() {
            private T decode(String data) {
                return codec.parse(JsonOps.INSTANCE,JsonParser.parseString(data)).getOrThrow(false,s->{});
            }
            public T read(ParticleType<T> type,PacketByteBuf buf){return decode(buf.readString());}
            public T read(ParticleType<T> type,StringReader reader) throws CommandSyntaxException {
                reader.skipWhitespace();
                int start=reader.getCursor(), depth=0;
                do {
                    if (!reader.canRead()) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedSymbol().createWithContext(reader,"}");
                    char c=reader.read();
                    if(c=='{') depth++;
                    if(c=='}') depth--;
                } while(depth>0);
                try {return decode(reader.getString().substring(start,reader.getCursor()));}
                catch(RuntimeException ex){throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedSymbol().createWithContext(reader,"particle JSON");}
            }
        };
    }
}
