package ro.remedia;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ImageService {
    static final int MAX_BYTES = 5 * 1024 * 1024;
    static final String PREFIX = "/api/v1/images/";
    private final Images images;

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
