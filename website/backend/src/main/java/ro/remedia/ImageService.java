package ro.remedia;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.luciad.imageio.webp.WebPImageReaderSpi;
import com.luciad.imageio.webp.WebPReadParam;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ImageService {
    static final int MAX_BYTES = 5 * 1024 * 1024;
    static final String PREFIX = "/api/v1/images/";
    static final String SHARE_SUFFIX = "/share";
    private static final int SHARE_SIDE = 1200;
    record ShareImage(String mediaType,byte[] bytes) {}

    private final Images images;
    private final Cache<String,ShareImage> shareImages = Caffeine.newBuilder().maximumWeight(2 * 1024 * 1024)
        .weigher((String id,ShareImage image) -> image.bytes().length).build();

    ImageService(Images images) { this.images = images; }

    @Transactional
    ImageEntity save(byte[] bytes) {
        if (bytes.length > MAX_BYTES) throw ApiFailure.invalid("Imaginea poate avea cel mult 5 MB.");
        return images.save(new ImageEntity(detect(bytes),bytes));
    }

    @Transactional
    String resolve(String source) {
        if (source.startsWith(PREFIX)) return get(source.substring(PREFIX.length())).id;
        if (source.startsWith("data:")) {
            int delimiter = source.indexOf(',');
            if (delimiter < 0 || !source.substring(0,delimiter).matches("data:image/(jpeg|png|webp);base64")) {
                throw ApiFailure.invalid("Formatul imaginii din import nu este acceptat.");
            }
            try {
                byte[] bytes = Base64.getDecoder().decode(source.substring(delimiter + 1));
                if (!source.substring(5,delimiter-7).equals(detect(bytes))) throw ApiFailure.invalid("Tipul imaginii nu corespunde conținutului.");
                return save(bytes).id;
            } catch (IllegalArgumentException ex) { throw ApiFailure.invalid("Imaginea din import nu este validă."); }
        }
        if (source.matches("/images/[A-Za-z0-9/_.,%() -]+\\.(webp|jpe?g|png)") && !source.contains("..")) {
            try (var stream = new ClassPathResource("static" + source).getInputStream()) {
                return save(stream.readNBytes(MAX_BYTES + 1)).id;
            } catch (IOException ex) { throw ApiFailure.invalid("Imaginea originală nu a fost găsită."); }
        }
        throw ApiFailure.invalid("Folosește o imagine încărcată sau inclusă în export.");
    }

    ImageEntity get(String id) { return images.findById(id).orElseThrow(() -> ApiFailure.missing("Imaginea nu a fost găsită.")); }

    // Decode one preview at a time to stay within the website heap during crawler bursts.
    synchronized ShareImage share(String id) throws IOException {
        var cached = shareImages.getIfPresent(id);
        if (cached != null) return cached;
        var image = get(id);
        if (!image.mediaType.equals("image/webp")) return new ShareImage(image.mediaType,image.bytes);
        var preview = new ShareImage("image/jpeg",shareJpeg(image.bytes));
        shareImages.put(id,preview);
        return preview;
    }

    private byte[] shareJpeg(byte[] webp) throws IOException {
        boolean animated = webp.length > 20 && ascii(webp,12,4).equals("VP8X") && (webp[20] & 2) != 0;
        var reader = animated
            ? new com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi().createReaderInstance(null)
            : new WebPImageReaderSpi().createReaderInstance(null);
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(webp))) {
            reader.setInput(input);
            int width = reader.getWidth(0);
            int height = reader.getHeight(0);
            int longestSide = Math.max(width,height);
            var parameters = reader.getDefaultReadParam();
            if (parameters instanceof WebPReadParam scaling && longestSide > SHARE_SIDE) {
                double ratio = (double) SHARE_SIDE / longestSide;
                scaling.setUseScaling(true);
                scaling.setScaledWidth(Math.max(1,(int)Math.round(width * ratio)));
                scaling.setScaledHeight(Math.max(1,(int)Math.round(height * ratio)));
            } else if (animated) {
                // The Java animation reader allocates a full-size frame before subsampling.
                if ((long) width * height > 1_000_000) throw ApiFailure.invalid("Imaginea animată este prea mare pentru previzualizare.");
                int sample = Math.max(1,Math.ceilDiv(longestSide,SHARE_SIDE));
                parameters.setSourceSubsampling(sample,sample,0,0);
            }
            var source = reader.read(0,parameters);
            var rgb = new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_RGB);
            var graphics = rgb.createGraphics();
            try {
                graphics.drawImage(source,0,0,Color.WHITE,null);
            } finally {
                graphics.dispose();
            }
            var output = new ByteArrayOutputStream();
            ImageIO.write(rgb,"jpeg",output);
            return output.toByteArray();
        } finally {
            reader.dispose();
        }
    }


    String portable(String id) {
        var image = get(id);
        return "data:" + image.mediaType + ";base64," + Base64.getEncoder().encodeToString(image.bytes);
    }

    static String detect(byte[] bytes) {
        if (bytes.length > 12) {
            if (bytes[0] == (byte)0xff && bytes[1] == (byte)0xd8 && bytes[2] == (byte)0xff) return "image/jpeg";
            if (bytes[0] == (byte)0x89 && ascii(bytes,1,7).equals("PNG\r\n\u001a\n")) return "image/png";
            if (bytes.length >= 20 && ascii(bytes,0,4).equals("RIFF") && ascii(bytes,8,4).equals("WEBP")
                && ascii(bytes,12,4).matches("VP8[ LX]")) return "image/webp";
        }
        throw ApiFailure.invalid("Alege o imagine JPG, PNG sau WebP validă.");
    }

    private static String ascii(byte[] bytes,int start,int length) {
        return new String(bytes,start,length,StandardCharsets.US_ASCII);
    }
}
