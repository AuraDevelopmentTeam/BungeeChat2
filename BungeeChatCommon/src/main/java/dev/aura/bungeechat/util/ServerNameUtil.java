package dev.aura.bungeechat.util;

import com.typesafe.config.Config;
import dev.aura.bungeechat.config.Configuration;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.ChatServer;
import dev.aura.bungeechat.platform.Platform;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ServerNameUtil {
  private static Map<String, String> aliasMapping = new HashMap<>();

  public static Optional<ChatServer> getServerInfo(String serverName) {
    return Platform.get().getServers().values().stream()
        .map(ChatServer.class::cast)
        .filter(server -> serverName.equalsIgnoreCase(server.getName()))
        .findAny();
  }

  public static Optional<String> verifyServerName(String serverName) {
    return getServerInfo(serverName).map(ChatServer::getName);
  }

  public static Optional<String> verifyServerName(String serverName, ChatSender sender) {
    final Optional<String> verifiedServerName = verifyServerName(serverName);

    if (!verifiedServerName.isPresent()) {
      MessagesService.sendMessage(sender, Messages.UNKNOWN_SERVER.get(sender, serverName));
    }

    return verifiedServerName;
  }

  public static List<String> getServerNames() {
    return new ArrayList<>(Platform.get().getServers().keySet());
  }

  public static List<String> getMatchingServerNames(String partialName) {
    return getServerNames().stream()
        .filter(serverName -> serverName.startsWith(partialName))
        .collect(Collectors.toList());
  }

  public static String getServerAlias(ChatServer server) {
    return getServerAlias(server.getName());
  }

  public static String getServerAlias(String name) {
    return aliasMapping.getOrDefault(name, name);
  }

  public static void loadAliases() {
    Config section = Configuration.get().getConfig("ServerAlias");

    aliasMapping =
        section.root().entrySet().stream()
            .collect(
                Collectors.toMap(
                    Map.Entry::getKey, entry -> entry.getValue().unwrapped().toString()));
  }
}
