package net.bluegaria.auraintro.client.video;

//? if >=26.4 {
/*import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.TextureResources;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}

/**
 * The GPU texture one video scene is drawn from, together with the CPU-side image of the same size that
 * {@link VideoFrameSink} checks the frame size against and that the copying fallback upload goes through.
 *
 * <p>Up to 26.3 this is vanilla's {@code DynamicTexture}, which pairs exactly those two. 26.4 removed it
 * along with the rest of the {@code AbstractTexture} family (textures became {@code TextureResources}
 * records handed out by texture providers), so from there on this class pairs them itself: the same
 * zero-filled image and RGBA8 texture {@code DynamicTexture} created.</p>
 *
 * <p>Filtered linearly where the texture carries its filter (before 26.1; from 26.1 on the sampler is
 * chosen per draw, see {@code VideoTextureLayer.videoSampler}). Minecraft creates dynamic textures
 * point-sampled, which makes a video scaled to the screen look blocky.</p>
 */
//? if >=26.4 {
/*public final class VideoTexture implements AutoCloseable {

    private final NativeImage pixels;
    private final TextureResources resources;

    VideoTexture(String label, int width, int height) {
        this.pixels = new NativeImage(width, height, true);
        // from2dImage uploads the (still empty) image but does not take it over: it stays ours, for the
        // size checks and the fallback upload, and is closed with the texture.
        this.resources = TextureResources.from2dImage(() -> label, this.pixels,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
    }

    public NativeImage getPixels() {
        return this.pixels;
    }

    public GpuTexture getTexture() {
        return this.resources.texture();
    }

    public GpuTextureView getTextureView() {
        return this.resources.textureView();
    }

    /^* Uploads the whole image, as {@code DynamicTexture.upload()} did. ^/
    public void upload() {
        this.pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), this.resources.texture());
    }

    @Override
    public void close() {
        this.resources.close();
        this.pixels.close();
    }
}
*///?} else if >=26.1 {
public final class VideoTexture extends DynamicTexture {

    VideoTexture(String label, int width, int height) {
        super(() -> label, width, height, true);
    }
}
//?} else if 1.21.11 {
/*public final class VideoTexture extends DynamicTexture {

    VideoTexture(String label, int width, int height) {
        super(() -> label, width, height, true);
        // 1.21.11 keeps the sampler on the texture, and innerBlit draws with it.
        this.sampler = com.mojang.blaze3d.systems.RenderSystem.getSamplerCache()
                .getClampToEdge(com.mojang.blaze3d.textures.FilterMode.LINEAR);
    }
}
*///?} else if >=1.21.5 {
/*public final class VideoTexture extends DynamicTexture {

    VideoTexture(String label, int width, int height) {
        super(() -> label, width, height, true);
        setFilter(true, false);
    }
}
*///?} else {
/*public final class VideoTexture extends DynamicTexture {

    VideoTexture(String label, int width, int height) {
        super(width, height, true);
        setFilter(true, false);
    }
}
*///?}
