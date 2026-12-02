package dev.aura.bungeechat.testhelpers;

import dev.aura.bungeechat.platform.ChatServer;
import dev.aura.bungeechat.platform.Platform;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.BeforeClass;
import org.mockito.Mockito;

public abstract class ServerInfoTest {
  @SuppressFBWarnings(
      value = {"MS_PKGPROTECT", "MS_CANNOT_BE_FINAL"},
      justification = "Child classes need access to it.")
  protected static Map<String, ChatServer> servers;

  @BeforeClass
  public static void setupProxyServer() {
    servers = new LinkedHashMap<>(); // LinkedHashMaps keep insertion order

    addMockServer("main");
    addMockServer("hub1");
    addMockServer("hub2");
    addMockServer("test");

    final TestPlatform platform =
        Platform.isAvailable() && (Platform.get() instanceof TestPlatform)
            ? (TestPlatform) Platform.get()
            : new TestPlatform();

    platform.setServers(servers);
    Platform.set(platform);
  }

  private static void addMockServer(String serverName) {
    final ChatServer server = Mockito.mock(ChatServer.class);

    Mockito.when(server.getName()).thenReturn(serverName);

    servers.put(serverName, server);
  }
}
