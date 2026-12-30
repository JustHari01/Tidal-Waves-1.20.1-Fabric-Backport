package net.superkat.tidal.sprite;

import net.fabricmc.fabric.api.resource.ResourceReloadListenerKeys;
import net.fabricmc.fabric.api.resource.SimpleResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import net.superkat.tidal.Tidal;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * This is an alternative to Minecraft's particle texture system.<br><br>
 * Because SpriteIdentifier's Sprites are always ticking their animation, I can't have different timed animations for different waves.<br><br>
 * Particle's fix for this is splitting each frame into its own texture, and using their own ResourceReloader.<br><br>
 * My fix for this is using my own metadata (given via .mcmeta) which says the frame height/width/time, and using my own resource loader. The normal sprite metadata is ignored completely, disallowing the animation to be setup in my atlas.
 */
public class TidalSpriteHandler implements SimpleResourceReloadListener<SpriteLoader.StitchResult> {
    public static final String MOD_ID = Tidal.MOD_ID;
    public static final Identifier WAVE_ATLAS_ID = new Identifier(MOD_ID, "textures/atlas/waves.png");
    private static final Identifier TEXTURE_SOURCE_PATH = new Identifier(MOD_ID, "wave");

    static volatile java.util.Map<Identifier,WaveResourceMetadata> frames=java.util.Map.of();

    public SpriteAtlasTexture atlas;

    public Sprite getSprite(Identifier id) {
        return this.atlas.getSprite(id);
    }

    @Override
    public CompletableFuture<SpriteLoader.StitchResult> load(ResourceManager manager, Profiler profiler, Executor executor) {
        if(this.atlas == null) {
            this.atlas = new SpriteAtlasTexture(WAVE_ATLAS_ID);
            MinecraftClient.getInstance().getTextureManager().registerTexture(this.atlas.getId(), this.atlas);
        }

        return SpriteLoader.fromAtlas(this.atlas)
                .load(manager, TEXTURE_SOURCE_PATH, 0, executor);
    }

    @Override
    public CompletableFuture<Void> apply(SpriteLoader.StitchResult stitchResult, ResourceManager manager, Profiler profiler, Executor executor) {
        return CompletableFuture.runAsync(() -> {
            profiler.startTick();
            profiler.push("upload");
            var metadata=new java.util.HashMap<Identifier,WaveResourceMetadata>();
            manager.findResources("textures/wave",id->id.getPath().endsWith(".png")).forEach((id,resource)->{
                String path=id.getPath();
                var spriteId=new Identifier(id.getNamespace(),path.substring("textures/wave/".length(),path.length()-4));
                try {
                    resource.getMetadata().decode(WaveResourceMetadata.SERIALIZER).ifPresent(value->metadata.put(spriteId,value));
                } catch(java.io.IOException ex) {
                    org.slf4j.LoggerFactory.getLogger("tidal").warn("Cannot read wave metadata for {}",id,ex);
                }
            });
            frames=java.util.Map.copyOf(metadata);
            this.atlas.upload(stitchResult);
            profiler.pop();
            profiler.endTick();
        }, executor);
    }

    public void clearAtlas() {
        if(this.atlas!=null) this.atlas.clear();
    }

    @Override
    public Identifier getFabricId() {
        return new Identifier(MOD_ID,"wave_atlas");
    }

}
