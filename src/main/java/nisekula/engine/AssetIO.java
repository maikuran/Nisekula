package nisekula.engine;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads assets from the development tree or from the packaged executable JAR. */
public final class AssetIO {
    private AssetIO() {}

    public static byte[] readBytes(String path) throws IOException {
        Path file = Path.of(path);
        if (Files.isRegularFile(file)) return Files.readAllBytes(file);
        String resource = path.replace('\\', '/');
        if (resource.startsWith("src/main/resources/")) resource = resource.substring("src/main/resources/".length());
        while (resource.startsWith("/")) resource = resource.substring(1);
        try (InputStream in = AssetIO.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new IOException("Asset not found on disk or classpath: " + path);
            return in.readAllBytes();
        }
    }

    public static String readText(String path) throws IOException {
        return new String(readBytes(path), java.nio.charset.StandardCharsets.UTF_8);
    }
}
