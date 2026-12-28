package starman.apified.api.network.rule_sync;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gamerules.GameRule;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class RuleSyncRegistry {
    public record Entry(
            Identifier ruleId,
            Supplier<GameRule<Boolean>> ruleSupplier,
            int syncIntervalTicks,
            boolean syncOnDimensionChange
    ) {
        public Entry {
            Objects.requireNonNull(ruleId, "ruleId");
            Objects.requireNonNull(ruleSupplier, "ruleSupplier");
            if (syncIntervalTicks <= 0) {
                throw new IllegalArgumentException("syncIntervalTicks must be > 0");
            }
        }

        public GameRule<Boolean> rule() {
            return ruleSupplier.get();
        }
    }

    private static final List<Entry> ENTRIES = new CopyOnWriteArrayList<>();

    private RuleSyncRegistry() {}

    public static void register(Identifier ruleId, Supplier<GameRule<Boolean>> ruleSupplier, int syncIntervalTicks) {
        register(ruleId, ruleSupplier, syncIntervalTicks, false);
    }

    public static void register(
            Identifier ruleId,
            Supplier<GameRule<Boolean>> ruleSupplier,
            int syncIntervalTicks,
            boolean syncOnDimensionChange
    ) {
        ENTRIES.add(new Entry(ruleId, ruleSupplier, syncIntervalTicks, syncOnDimensionChange));
    }

    public static Collection<Entry> all() {
        return List.copyOf(ENTRIES);
    }
}