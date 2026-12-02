package dev.aura.bungeechat.bungee;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Map;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class BungeeLegacyConfigReaderTest {
  @Rule public TemporaryFolder folder = new TemporaryFolder();

  private File writeYaml(String... lines) throws IOException {
    final File file = folder.newFile("config.yml");
    Files.write(file.toPath(), Arrays.asList(lines), StandardCharsets.UTF_8);
    return file;
  }

  @Test
  @SuppressWarnings("unchecked")
  public void migratesValuesFromOldYamlConfig() throws Exception {
    final File oldConfig =
        writeYaml(
            "AccountDataBase:",
            "  enabled: true",
            "  ip: db.example.com",
            "  port: 3307",
            "  database: chat",
            "  user: bc",
            "  password: secret",
            "  tablePrefix: bc_",
            "Formats:",
            "  globalChat: '&8[G] %name%: %message%'",
            "Settings:",
            "  Modules:",
            "    MOTD:",
            "      message:",
            "      - line1",
            "      - line2",
            "    Alert:",
            "      enabled: true",
            "      aliases:",
            "      - bc",
            "  ServerAlias:",
            "    lobby: Lobby");

    final Map<String, Object> config = BungeeLegacyConfigReader.read(oldConfig);

    final Map<String, Object> database = (Map<String, Object>) config.get("AccountDatabase");
    assertEquals(true, database.get("enabled"));
    assertEquals("db.example.com", database.get("ip"));
    assertEquals(3307, database.get("port"));
    assertEquals("bc_", database.get("tablePrefix"));

    final Map<String, Object> formats = (Map<String, Object>) config.get("Formats");
    assertEquals("&8[G] %name%: %message%", formats.get("globalChat"));
    assertEquals("line1\nline2", formats.get("motd"));

    final Map<String, Object> modules = (Map<String, Object>) config.get("Modules");
    final Map<String, Object> alert = (Map<String, Object>) modules.get("Alert");
    assertEquals(true, alert.get("enabled"));
    assertEquals(Arrays.asList("bc"), alert.get("aliases"));
  }

  @Test
  public void missingValuesUseDefaults() throws Exception {
    final Map<String, Object> config = BungeeLegacyConfigReader.read(writeYaml("Formats: {}"));

    assertEquals(
        Arrays.asList("AccountDatabase", "Formats", "Modules", "PrefixDefaults", "ServerAlias"),
        Arrays.asList(config.keySet().toArray()));
  }
}
