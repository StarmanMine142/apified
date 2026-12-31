package starman.apified.impl;

import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import starman.apified.ApifiedCommon;
import starman.apified.api.credits.CreditEntry;
import starman.apified.api.credits.CreditsRegistry;
import starman.apified.api.credits.TextAlignment;
import starman.apified.api.formatting.TextFormattingApi;

import java.util.List;

public final class Credits {
    private Credits() {}

    public static void register() {
        CreditsRegistry.register(CreditEntry.ofDynamicLines(
                Identifier.fromNamespaceAndPath(ApifiedCommon.MOD_ID, "credits"),
                0,
                Component.translatable("apified.credits.title"),
                () -> List.of(
                        TextFormattingApi.rainbowAnimated(Component.translatable("apified.credits.authors")),
                        Component.literal("Starman (StarmanMine142)"),
                        Component.literal(""),
                        Component.translatable("apified.credits.taken").withStyle(ChatFormatting.GOLD),
                        Component.literal("UNDERTALE/DELTARUNE - ").append(Component.translatable("apified.credits.utdr").withStyle(ChatFormatting.WHITE))
                ),
                TextAlignment.CENTER
        ));
    }
}