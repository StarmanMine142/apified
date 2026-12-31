package starman.apified.api.credits;

import net.minecraft.resources.Identifier;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class CreditsRegistry {
    private static final Map<Identifier, CreditEntry> ENTRIES = new ConcurrentHashMap<>();

    private static final Comparator<CreditEntry> ENTRY_ORDER = Comparator
            .comparingInt(CreditEntry::priority)
            .thenComparing(entry -> entry.title().getString().toLowerCase(Locale.ROOT))
            .thenComparing(entry -> entry.id().toString());

    private CreditsRegistry() {}

    public static void register(CreditEntry entry) {
        Objects.requireNonNull(entry, "entry");
        ENTRIES.put(entry.id(), entry);
    }

    public static boolean unregisterMod(String modId) {
        Objects.requireNonNull(modId, "modId");
        return ENTRIES.keySet().removeIf(id -> id.getNamespace().equals(modId));
    }

    public static boolean unregister(Identifier id) {
        Objects.requireNonNull(id, "id");
        return ENTRIES.remove(id) != null;
    }

    public static List<CreditEntry> getSortedEntries() {
        return ENTRIES.values().stream()
                .sorted(ENTRY_ORDER)
                .toList();
    }
}