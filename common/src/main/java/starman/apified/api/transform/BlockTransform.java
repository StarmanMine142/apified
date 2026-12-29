package starman.apified.api.transform;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BlockTransform {
    private static final Gson GSON = new Gson();
    private static final String FILE_PATH = "transform/blocks.json";
    private static final List<TransformRule> RULES = new ArrayList<>();

    private BlockTransform() {}

    public record ItemMatcher(@Nullable TagKey<Item> tag, @Nullable Item item) {
        public boolean matches(ItemStack stack) {
            if (stack.isEmpty()) return false;
            return tag != null ? stack.is(tag) : item != null && stack.is(item);
        }
    }

    public record BlockMatcher(@Nullable TagKey<Block> tag, @Nullable Block block) {
        public boolean matches(BlockState state, ServerLevel level) {
            if (tag != null) {
                return level.registryAccess()
                        .lookup(Registries.BLOCK)
                        .flatMap(lookup -> lookup.get(tag))
                        .map(named -> named.stream().anyMatch(h -> h.value() == state.getBlock()))
                        .orElse(false);
            }
            return block != null && state.is(block);
        }
    }

    public record TransformRule(
            ItemMatcher item,
            BlockMatcher oldBlock,
            Block newBlock,
            @Nullable Item dropped,
            @Nullable SoundEvent sound,
            int damage
    ) {
        public boolean matches(BlockState state, ServerLevel level, ItemStack stack) {
            if (state.is(newBlock)) return false;
            return oldBlock.matches(state, level) && item.matches(stack);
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
        if (!hasString(obj, "item") || !hasString(obj, "old_block") || !hasString(obj, "new_block")) {
            return null;
        }

        ItemMatcher item = parseItemMatcher(obj.get("item").getAsString());
        BlockMatcher oldBlock = parseBlockMatcher(obj.get("old_block").getAsString());
        Block newBlock = resolve(BuiltInRegistries.BLOCK, Registries.BLOCK, obj.get("new_block").getAsString());
        if (item == null || oldBlock == null || newBlock == null) return null;

        Item dropped = hasString(obj, "dropped")
                ? resolve(BuiltInRegistries.ITEM, Registries.ITEM, obj.get("dropped").getAsString())
                : null;

        SoundEvent sound = hasString(obj, "sound")
                ? resolve(BuiltInRegistries.SOUND_EVENT, Registries.SOUND_EVENT, obj.get("sound").getAsString())
                : null;

        int damage = 1;
        if (obj.has("damage") && !obj.get("damage").isJsonNull()) {
            Integer parsed = parseNonNegativeInt(obj.get("damage"));
            if (parsed == null) return null;
            damage = parsed;
        }

        return new TransformRule(item, oldBlock, newBlock, dropped, sound, damage);
    }

    private static boolean hasString(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() && obj.get(key).isJsonPrimitive() && obj.get(key).getAsJsonPrimitive().isString();
    }

    @Nullable
    private static Integer parseNonNegativeInt(JsonElement element) {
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
    private static BlockMatcher parseBlockMatcher(String raw) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith("#")) {
            Identifier id = Identifier.tryParse(trimmed.substring(1));
            return id != null ? new BlockMatcher(TagKey.create(Registries.BLOCK, id), null) : null;
        }
        Block block = resolve(BuiltInRegistries.BLOCK, Registries.BLOCK, trimmed);
        return block != null ? new BlockMatcher(null, block) : null;
    }

    @Nullable
    private static <T> T resolve(Registry<T> registry, ResourceKey<? extends Registry<T>> registryKey, String raw) {
        Identifier id = Identifier.tryParse(raw.trim());
        if (id == null) return null;
        return registry.get(ResourceKey.create(registryKey, id)).map(Holder.Reference::value).orElse(null);
    }

    public static InteractionResult tryTransform(ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
        BlockState state = level.getBlockState(pos);
        ItemStack heldStack = player.getItemInHand(hand);

        for (TransformRule rule : RULES) {
            if (!rule.matches(state, level, heldStack)) continue;

            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof Container container) {
                Containers.dropContents(level, pos, container);
                container.clearContent();
            }

            level.setBlock(pos, rule.newBlock().defaultBlockState(), Block.UPDATE_ALL);

            if (rule.dropped() != null) {
                level.addFreshEntity(new ItemEntity(
                        level,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        new ItemStack(rule.dropped())
                ));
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
                level.playSound(null, pos, rule.sound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            player.swing(hand, true);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}