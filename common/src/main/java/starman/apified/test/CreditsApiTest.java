package starman.apified.test;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import starman.apified.api.credits.CreditEntry;
import starman.apified.api.credits.CreditsRegistry;
import starman.apified.api.credits.TextAlignment;
import starman.apified.api.formatting.TextFormattingApi;
import starman.apified.api.platform.Platform;

import java.util.List;

public final class CreditsApiTest {
    private CreditsApiTest() {}

    public static void registerTestEntries() {
        if (!Platform.isDevelopmentEnvironment()) {
            return;
        }

        CreditsRegistry.register(CreditEntry.ofLines(
                Identifier.fromNamespaceAndPath("test_alpha", "credits"),
                999,
                TextFormattingApi.rainbowStatic("Alpha Mod"),
                List.of(
                        Component.literal("First by priority (999) and first alphabetically among ones.").withStyle(ChatFormatting.GOLD),
                        Component.literal("Title built with a static rainbow.").withStyle(ChatFormatting.GRAY)
                )
        ));

        CreditsRegistry.register(CreditEntry.ofLines(
                Identifier.fromNamespaceAndPath("test_beta", "credits"),
                999,
                Component.literal("Beta Mod"),
                List.of(
                        Component.literal("Also priority 999, but comes after Alpha Mod alphabetically.").withStyle(ChatFormatting.AQUA)
                )
        ));

        CreditsRegistry.register(CreditEntry.ofText(
                Identifier.fromNamespaceAndPath("test_gamma", "credits"),
                1000,
                Component.literal("Gamma Mod"),
                Component.literal("Priority 1000 — listed below entries with priority 999.").withStyle(ChatFormatting.GREEN)
        ));

        CreditsRegistry.register(CreditEntry.ofLines(
                Identifier.fromNamespaceAndPath("test_center", "credits"),
                1001,
                Component.literal("Centered Mod"),
                List.of(
                        Component.literal("This entry is centered across the column.").withStyle(ChatFormatting.YELLOW),
                        Component.literal("Second centered line.").withStyle(ChatFormatting.GRAY)
                ),
                TextAlignment.CENTER
        ));

        CreditsRegistry.register(CreditEntry.ofLines(
                Identifier.fromNamespaceAndPath("test_right", "credits"),
                1002,
                Component.literal("Right Aligned Mod"),
                List.of(
                        Component.literal("This entry is aligned to the right edge.").withStyle(ChatFormatting.LIGHT_PURPLE),
                        Component.literal("Second right-aligned line.").withStyle(ChatFormatting.GRAY)
                ),
                TextAlignment.RIGHT
        ));

        CreditsRegistry.register(CreditEntry.custom(
                Identifier.fromNamespaceAndPath("test_formatting", "credits"),
                1003,
                Component.literal("Formatting Demo"),
                List.of(Component.literal("Fallback text")),
                (graphics, left, top, width, mouseX, mouseY, partialTick) -> {
                    int lineHeight = 16;
                    if (graphics != null) {
                        var font = Minecraft.getInstance().font;
                        int y = top;

                        graphics.text(font, TextFormattingApi.rainbowAnimated("Real-time animated rainbow"), left, y, 0xFFFFFFFF, true);
                        y += lineHeight + 4;

                        graphics.text(font, TextFormattingApi.rainbowStatic("Static rainbow per character"), left, y, 0xFFFFFFFF, true);
                        y += lineHeight + 6;

                        TextFormattingApi.drawJitter(
                                graphics,
                                font,
                                Component.literal("Jittering text in config reset style"),
                                left,
                                y,
                                0xFFFFFFFF,
                                true,
                                2.5F
                        );
                        y += lineHeight + 8;

                        for (int i = 0; i < 35; i++) {
                            int color = (i % 2 == 0) ? 0xFFFFFFFF : 0xFFB0E0FF;
                            graphics.text(font, Component.literal("Line #" + (i + 1) + " — scroll test"), left, y, color, true);
                            y += lineHeight;
                        }
                    }
                    return 35 * lineHeight + 70;
                }
        ));
    }
}