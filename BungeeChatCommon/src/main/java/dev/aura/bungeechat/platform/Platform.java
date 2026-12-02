package dev.aura.bungeechat.platform;

import lombok.experimental.UtilityClass;

/** Holds the {@link ChatPlatform} BungeeChat currently runs on. */
@UtilityClass
public class Platform {
  private static ChatPlatform instance;

  public static ChatPlatform get() {
    return instance;
  }

  public static boolean isAvailable() {
    return instance != null;
  }

  public static void set(ChatPlatform platform) {
    instance = platform;
  }
}
