package qa.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Properties;

public final class TestData {
    private static final Properties VALUES = load();

    private TestData() {}

    public static String required(String key) {
        String value = System.getProperty(key, VALUES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing test setting: " + key);
        }
        return value;
    }

    public static int integer(String key) {
        return Integer.parseInt(required(key));
    }

    public static String textResource(String name) {
        try (InputStream in = resource(name).openStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + name, e);
        }
    }

    public static Path resourcePath(String name) {
        try {
            return Path.of(resource(name).toURI()).toAbsolutePath();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid resource URI: " + name, e);
        }
    }

    private static Properties load() {
        try (InputStream in = resource("test.properties").openStream()) {
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load test.properties", e);
        }
    }

    private static URL resource(String name) {
        URL url = TestData.class.getClassLoader().getResource(name);
        if (url == null) {
            throw new IllegalArgumentException("Missing test resource: " + name);
        }
        return url;
    }
}
