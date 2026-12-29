package starman.apified.api.network.rule_sync;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import starman.apified.ApifiedCommon;

public record RuleSyncPayload(Identifier ruleId, boolean enabled) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(ApifiedCommon.MOD_ID, "rule_sync");
    public static final Type<RuleSyncPayload> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, RuleSyncPayload> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, RuleSyncPayload::ruleId,
            ByteBufCodecs.BOOL, RuleSyncPayload::enabled,
            RuleSyncPayload::new
    );

    @Override
    public Type<RuleSyncPayload> type() {
        return TYPE;
    }
}