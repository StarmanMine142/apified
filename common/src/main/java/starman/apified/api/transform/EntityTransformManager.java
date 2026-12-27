package starman.apified.api.transform;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import starman.apified.impl.gamerule.GameRules;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class EntityTransformManager {

    private static final Gson GSON = new Gson();
    private static final String FILE_PATH = "transform/entities.json";
    private static final List<TransformRule> RULES = new ArrayList<>();

    private EntityTransformManager() {}

    public record ItemMatcher(@Nullable TagKey<Item> tag, @Nullable Item item) {
        public boolean matches(ItemStack stack) {
            if (stack.isEmpty()) return false;
            return tag != null ? stack.is(tag) : item != null && stack.is(item);
        }
    }

    public record EntityMatcher(@Nullable TagKey<EntityType<?>> tag, @Nullable EntityType<?> type) {
        public boolean matches(Entity entity) {
            if (tag != null) {
                return entity.level().registryAccess()
                        .lookup(Registries.ENTITY_TYPE)
                        .flatMap(lookup -> lookup.get(tag))
                        .map(named -> named.stream().anyMatch(h -> h.value() == entity.getType()))
                        .orElse(false);
            }
            return type != null && entity.getType() == type;
        }
    }

    public record TransformRule(
            ItemMatcher item,
            EntityMatcher oldEntity,
            EntityType<?> newEntity,
            @Nullable Item dropped,
            @Nullable SoundEvent sound,
            boolean shift,
            int damage,
            boolean stillRide,
            @Nullable Integer maxStillRiders
    ) {
        public boolean matches(Entity target, Player player, ItemStack stack) {
            if (shift && !player.isSecondaryUseActive()) return false;
            if (target.getType() == newEntity) return false;
            return oldEntity.matches(target) && item.matches(stack);
        }
    }

    public static void reload(ResourceManager resourceManager) {
        RULES.clear();
        Map<Identifier, List<Resource>> grouped = resourceManager.listResourceStacks(
                "transform",
                id -> id.getPath().equals(FILE_PATH)
        );

        for (List<Resource> resources : grouped.values()) {
            for (Resource resource : resources) {
                try (InputStreamReader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                    JsonElement root = GSON.fromJson(reader, JsonElement.class);
                    if (root == null || !root.isJsonObject()) continue;
                    for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject().entrySet()) {
                        JsonElement element = entry.getValue();
                        if (element.isJsonObject()) {
                            TransformRule rule = parseRule(element.getAsJsonObject());
                            if (rule != null) RULES.add(rule);
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Nullable
    private static TransformRule parseRule(JsonObject obj) {
        if (!hasString(obj, "item") || !hasString(obj, "old_entity") || !hasString(obj, "new_entity")) {
            return null;
        }

        ItemMatcher item = parseItemMatcher(obj.get("item").getAsString());
        EntityMatcher oldEntity = parseEntityMatcher(obj.get("old_entity").getAsString());
        EntityType<?> newEntity = resolve(BuiltInRegistries.ENTITY_TYPE, Registries.ENTITY_TYPE, obj.get("new_entity").getAsString());
        if (item == null || oldEntity == null || newEntity == null) return null;

        Item dropped = hasString(obj, "dropped")
                ? resolve(BuiltInRegistries.ITEM, Registries.ITEM, obj.get("dropped").getAsString())
                : null;

        SoundEvent sound = hasString(obj, "sound")
                ? resolve(BuiltInRegistries.SOUND_EVENT, Registries.SOUND_EVENT, obj.get("sound").getAsString())
                : null;

        boolean shift = true;
        if (obj.has("shift") && obj.get("shift").isJsonPrimitive() && obj.get("shift").getAsJsonPrimitive().isBoolean()) {
            shift = obj.get("shift").getAsBoolean();
        }

        int damage = 1;
        if (obj.has("damage") && !obj.get("damage").isJsonNull()) {
            Integer parsed = parseDamage(obj.get("damage"));
            if (parsed == null) return null;
            damage = parsed;
        }

        boolean stillRide = true;
        if (obj.has("still_ride") && obj.get("still_ride").isJsonPrimitive() && obj.get("still_ride").getAsJsonPrimitive().isBoolean()) {
            stillRide = obj.get("still_ride").getAsBoolean();
        }

        Integer maxStillRiders = null;
        if (obj.has("max_still_riders") && !obj.get("max_still_riders").isJsonNull()) {
            Integer parsed = parseDamage(obj.get("max_still_riders"));
            if (parsed == null) return null;
            maxStillRiders = parsed;
        }

        return new TransformRule(item, oldEntity, newEntity, dropped, sound, shift, damage, stillRide, maxStillRiders);
    }

    private static boolean hasString(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() && obj.get(key).isJsonPrimitive() && obj.get(key).getAsJsonPrimitive().isString();
    }

    @Nullable
    private static Integer parseDamage(JsonElement element) {
        if (!element.isJsonPrimitive()) return null;
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (primitive.isBoolean()) return null;
        try {
            long value = primitive.isNumber()
                    ? primitive.getAsLong()
                    : Long.parseLong(primitive.getAsString().trim());
            if (value < 0 || value > Integer.MAX_VALUE) return null;
            return (int) value;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @Nullable
    private static ItemMatcher parseItemMatcher(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith("#")) {
            Identifier id = Identifier.tryParse(trimmed.substring(1));
            return id != null ? new ItemMatcher(TagKey.create(Registries.ITEM, id), null) : null;
        }
        Item item = resolve(BuiltInRegistries.ITEM, Registries.ITEM, trimmed);
        return item != null ? new ItemMatcher(null, item) : null;
    }

    @Nullable
    private static EntityMatcher parseEntityMatcher(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith("#")) {
            Identifier id = Identifier.tryParse(trimmed.substring(1));
            return id != null ? new EntityMatcher(TagKey.create(Registries.ENTITY_TYPE, id), null) : null;
        }
        EntityType<?> type = resolve(BuiltInRegistries.ENTITY_TYPE, Registries.ENTITY_TYPE, trimmed);
        return type != null ? new EntityMatcher(null, type) : null;
    }

    @Nullable
    private static <T> T resolve(Registry<T> registry, ResourceKey<? extends Registry<T>> registryKey, String raw) {
        Identifier id = Identifier.tryParse(raw.trim());
        if (id == null) return null;
        return registry.get(ResourceKey.create(registryKey, id)).map(Holder.Reference::value).orElse(null);
    }

    private static boolean isVehicleInteractingEnabled(ServerLevel level) {
        if (GameRules.ENABLE_ENTITY_INTERACTING == null) {
            return true;
        }
        return level.getGameRules().get(GameRules.ENABLE_ENTITY_INTERACTING);
    }

    public static InteractionResult tryTransform(Entity target, Player player, InteractionHand hand) {
        if (target.level() instanceof ServerLevel serverLevel && !isVehicleInteractingEnabled(serverLevel)) {
            return InteractionResult.PASS;
        }

        ItemStack heldStack = player.getItemInHand(hand);

        for (TransformRule rule : RULES) {
            if (!rule.matches(target, player, heldStack)) continue;

            if (target.level().isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            if (!(target.level() instanceof ServerLevel serverLevel)) {
                return InteractionResult.PASS;
            }

            Entity replacement = rule.newEntity().create(serverLevel, EntitySpawnReason.COMMAND);
            if (replacement == null) continue;

            Entity vehicle = target.getVehicle();
            List<Entity> passengers = new ArrayList<>(target.getPassengers());

            if (target instanceof Container container) {
                Containers.dropContents(serverLevel, target, container);
                container.clearContent();
            }

            if (rule.dropped() != null) {
                serverLevel.addFreshEntity(new ItemEntity(
                        serverLevel, target.getX(), target.getY(), target.getZ(), new ItemStack(rule.dropped())
                ));
            }

            replacement.setPos(target.getX(), target.getY(), target.getZ());
            replacement.setYRot(target.getYRot());
            replacement.setXRot(target.getXRot());
            serverLevel.addFreshEntity(replacement);
            target.discard();

            if (rule.stillRide()) {
                target.ejectPassengers();
                if (vehicle != null && vehicle.isAlive()) {
                    replacement.startRiding(vehicle, true, false);
                }
                int maxRiders = rule.maxStillRiders() != null ? rule.maxStillRiders() : Integer.MAX_VALUE;
                int mountedCount = 0;
                for (Entity passenger : passengers) {
                    if (mountedCount >= maxRiders) break;
                    if (passenger.isAlive() && passenger.startRiding(replacement, true, false)) {
                        mountedCount++;
                    }
                }
            }

            if (!player.getAbilities().instabuild) {
                if (heldStack.isDamageableItem()) {
                    if (rule.damage() > 0) {
                        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                        heldStack.hurtAndBreak(rule.damage(), player, slot);
                    }
                } else {
                    heldStack.shrink(1);
                }
            }

            if (rule.sound() != null) {
                serverLevel.playSound(null, target.blockPosition(), rule.sound(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }

            player.swing(hand, true);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}