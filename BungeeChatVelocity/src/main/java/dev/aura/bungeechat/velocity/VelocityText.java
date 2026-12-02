package dev.aura.bungeechat.velocity;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

/**
 * Converts BungeeChat's legacy text ({@code §} codes) to Adventure components, the same way
 * BungeeCord's {@code TextComponent.fromLegacyText} does: hex colors in the {@code §x§r§r§g§g§b§b}
 * format and clickable links.
 */
@UtilityClass
public class VelocityText {
  private static final LegacyComponentSerializer SERIALIZER =
      LegacyComponentSerializer.builder()
          .character(LegacyComponentSerializer.SECTION_CHAR)
          .hexColors()
          .useUnusualXRepeatedCharacterHexFormat()
          .extractUrls()
          .build();

  public static Component fromLegacy(String message) {
    return SERIALIZER.deserialize(message);
  }

  /** Removes the color codes, for log files and the console. */
  public static String stripColors(String message) {
    return (message == null) ? null : message.replaceAll("§[0-9a-fA-Fk-oK-OrRxX]", "");
  }
}
