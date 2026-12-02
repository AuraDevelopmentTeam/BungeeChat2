package dev.aura.bungeechat.event;

import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatServer;
import lombok.Data;

/** A player is now connected to a server (first server included). */
@Data
public class ServerSwitchEvent {
  private final ChatPlayer player;

  /** Server the player comes from, {@code null} on the first connection or if unknown. */
  private final ChatServer from;
}
