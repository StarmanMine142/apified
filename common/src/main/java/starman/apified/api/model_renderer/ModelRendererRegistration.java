package starman.apified.api.model_renderer;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class ModelRendererRegistration {
    private static final List<LayerEntry> LAYERS = new CopyOnWriteArrayList<>();
    private static final List<RendererEntry<?>> RENDERERS = new CopyOnWriteArrayList<>();
    private static final AtomicReference<LayerRegistrar> LAYER_REGISTRAR = new AtomicReference<>();
    private static final AtomicReference<RendererRegistrar> RENDERER_REGISTRAR = new AtomicReference<>();

    private ModelRendererRegistration() {}

    @FunctionalInterface
    public interface LayerRegistrar {
        void register(ModelLayerLocation location, Supplier<LayerDefinition> definition);
    }

    @FunctionalInterface
    public interface RendererRegistrar {
        <T extends Entity> void register(EntityType<T> type, EntityRendererProvider<T> provider);
    }

    public static void registerLayer(ModelLayerLocation location, Supplier<LayerDefinition> definition) {
        LayerEntry entry = new LayerEntry(
                Objects.requireNonNull(location, "location"),
                Objects.requireNonNull(definition, "definition")
        );
        LAYERS.add(entry);
        LayerRegistrar registrar = LAYER_REGISTRAR.get();
        if (registrar != null) {
            registrar.register(entry.location(), entry.definition());
        }
    }

    public static <T extends Entity> void registerRenderer(
            EntityType<T> type,
            EntityRendererProvider<T> provider
    ) {
        RendererEntry<T> entry = new RendererEntry<>(
                Objects.requireNonNull(type, "type"),
                Objects.requireNonNull(provider, "provider")
        );
        RENDERERS.add(entry);
        RendererRegistrar registrar = RENDERER_REGISTRAR.get();
        if (registrar != null) {
            registrar.register(entry.type(), entry.provider());
        }
    }

    public static void fireLayers(LayerRegistrar registrar) {
        Objects.requireNonNull(registrar, "registrar");
        LAYER_REGISTRAR.set(registrar);
        for (LayerEntry entry : LAYERS) {
            registrar.register(entry.location(), entry.definition());
        }
    }

    @SuppressWarnings("unchecked")
    public static void fireRenderers(RendererRegistrar registrar) {
        Objects.requireNonNull(registrar, "registrar");
        RENDERER_REGISTRAR.set(registrar);
        for (RendererEntry<?> entry : RENDERERS) {
            registerEntry(registrar, (RendererEntry<Entity>) entry);
        }
    }

    private static <T extends Entity> void registerEntry(RendererRegistrar registrar, RendererEntry<T> entry) {
        registrar.register(entry.type(), entry.provider());
    }

    private record LayerEntry(ModelLayerLocation location, Supplier<LayerDefinition> definition) {}

    private record RendererEntry<T extends Entity>(EntityType<T> type, EntityRendererProvider<T> provider) {}
}