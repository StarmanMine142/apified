package starman.apified.api.modmenu;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.CustomValue;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ModMenuChild {
    private static volatile @Nullable Map<String, String> childToParent;

    private ModMenuChild() {}

    public static @Nullable String parentFor(String childId) {
        Map<String, String> index = getOrBuildIndex();
        String parent = index.get(childId);
        if (parent == null || parent.equals(childId)) {
            return null;
        }

        Set<String> visited = new HashSet<>();
        visited.add(childId);
        String current = parent;
        while (current != null) {
            if (!visited.add(current)) {
                return null;
            }
            current = index.get(current);
        }
        return parent;
    }

    private static Map<String, String> getOrBuildIndex() {
        Map<String, String> current = childToParent;
        if (current != null) {
            return current;
        }
        synchronized (ModMenuChild.class) {
            current = childToParent;
            if (current != null) {
                return current;
            }
            Map<String, String> built = buildIndex();
            childToParent = built;
            return built;
        }
    }

    private static Map<String, String> buildIndex() {
        Map<String, String> map = new HashMap<>();

        for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            String parentId = container.getMetadata().getId();
            CustomValue modMenuValue = container.getMetadata().getCustomValue("modmenu");
            if (modMenuValue == null || modMenuValue.getType() != CustomValue.CvType.OBJECT) {
                continue;
            }

            CustomValue childValue = modMenuValue.getAsObject().get("child");
            if (childValue == null) {
                continue;
            }

            collectChildren(parentId, childValue, map);
        }

        return Map.copyOf(map);
    }

    private static void collectChildren(String parentId, CustomValue childValue, Map<String, String> out) {
        switch (childValue.getType()) {
            case STRING -> {
                String childId = childValue.getAsString();
                if (!childId.isBlank() && !childId.equals(parentId)) {
                    out.putIfAbsent(childId, parentId);
                }
            }
            case ARRAY -> {
                for (CustomValue element : childValue.getAsArray()) {
                    collectChildren(parentId, element, out);
                }
            }
            default -> {
            }
        }
    }
}