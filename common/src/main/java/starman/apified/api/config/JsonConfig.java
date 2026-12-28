package starman.apified.api.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@SuppressWarnings("unused")
public class JsonConfig<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger(JsonConfig.class);

    private final Path path;
    private final Class<T> type;
    private final Supplier<T> factory;
    private final Gson gson;
    private T instance;

    public JsonConfig(Path path, Class<T> type, Supplier<T> factory) {
        this(path, type, factory, GsonBuilder::setPrettyPrinting);
    }

    public JsonConfig(
            Path path,
            Class<T> type,
            Supplier<T> factory,
            UnaryOperator<GsonBuilder> gsonCustomizer
    ) {
        this.path = Objects.requireNonNull(path, "path");
        this.type = Objects.requireNonNull(type, "type");
        this.factory = Objects.requireNonNull(factory, "factory");
        GsonBuilder builder = new GsonBuilder();
        if (gsonCustomizer != null) {
            builder = gsonCustomizer.apply(builder);
        }
        this.gson = builder.create();
        this.instance = factory.get();
    }

    public static <T> JsonConfig<T> of(Path configDir, String fileName, Class<T> type, Supplier<T> factory) {
        return new JsonConfig<>(configDir.resolve(fileName), type, factory);
    }

    public T get() {
        return this.instance;
    }

    public Path path() {
        return this.path;
    }

    public void load() {
        if (Files.notExists(this.path)) {
            this.instance = this.factory.get();
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(this.path, StandardCharsets.UTF_8)) {
            T loaded = this.gson.fromJson(reader, this.type);
            if (loaded != null) {
                this.instance = loaded;
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load config from {}", this.path, e);
        }
    }

    public void save() {
        try {
            Path parent = this.path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(this.path, StandardCharsets.UTF_8)) {
                this.gson.toJson(this.instance, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save config to {}", this.path, e);
        }
    }
}