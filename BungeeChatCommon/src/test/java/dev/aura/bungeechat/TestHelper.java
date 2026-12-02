package dev.aura.bungeechat;

import com.google.common.base.Preconditions;
import dev.aura.bungeechat.config.Configuration;
import dev.aura.bungeechat.platform.Platform;
import dev.aura.bungeechat.testhelpers.TestPlatform;
import java.io.IOException;
import lombok.experimental.UtilityClass;
import org.apache.commons.io.FileUtils;

@UtilityClass
public class TestHelper {
  private static BungeeChat bungeeChat;
  private static boolean hasInitRun = false;

  public static void initBungeeChat() {
    if (!hasInitRun) {
      final TestPlatform platform =
          Platform.isAvailable() && (Platform.get() instanceof TestPlatform)
              ? (TestPlatform) Platform.get()
              : new TestPlatform();

      bungeeChat = new BungeeChat(platform);
      bungeeChat.onLoad();

      hasInitRun = true;
    }

    Configuration.load();
  }

  public static void deinitBungeeChat() throws IOException {
    FileUtils.deleteDirectory(bungeeChat.getConfigFolder());
    Preconditions.checkState(
        bungeeChat.getConfigFolder().mkdirs(), "Could not create config folder");
  }
}
