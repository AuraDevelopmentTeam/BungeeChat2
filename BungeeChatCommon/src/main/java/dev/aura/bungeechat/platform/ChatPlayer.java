package dev.aura.bungeechat.platform;

import java.util.Optional;
import java.util.UUID;

/** A player connected to the proxy. */
public interface ChatPlayer extends ChatSender {
  UUID getUniqueId();

  String getDisplayName();

  int getPing();

  boolean isConnected();

  /**
   * The server the player is on, or, while connecting, the server the player is being sent to.
   *
   * @return the server or empty if unknown
   */
  Optional<ChatServer> getServer();
}
