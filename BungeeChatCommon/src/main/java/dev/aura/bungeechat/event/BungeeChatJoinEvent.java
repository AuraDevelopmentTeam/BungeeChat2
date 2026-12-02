package dev.aura.bungeechat.event;

import dev.aura.bungeechat.platform.ChatPlayer;
import lombok.Data;

/**
 * Event called as soon as a connection has a {@link ChatPlayer} and is ready to be connected to a
 * server.
 *
 * <p>Used by BungeeChat internally to make sure people joining while they are online don't cause
 * issues.
 */
@Data
public class BungeeChatJoinEvent {
  /** The player involved with this event. */
  private final ChatPlayer player;
}
