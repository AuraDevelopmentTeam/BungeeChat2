package dev.aura.bungeechat.event;

import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatServer;
import lombok.Data;

/**
 * Called when a player has changed servers.
 *
 * <p>Used by BungeeChat internally to make sure people joining while they are online don't cause
 * issues.
 */
@Data
public class BungeeChatServerSwitchEvent {
  /** Player whom the server is for. */
  private final ChatPlayer player;

  /** Server the player is switch from. {@code null} if unknown. */
  private final ChatServer from;

  public BungeeChatServerSwitchEvent(ChatPlayer player, ServerSwitchEvent event) {
    this(player, event.getFrom());
  }

  public BungeeChatServerSwitchEvent(ChatPlayer player, ChatServer from) {
    this.player = player;
    this.from = from;
  }
}
