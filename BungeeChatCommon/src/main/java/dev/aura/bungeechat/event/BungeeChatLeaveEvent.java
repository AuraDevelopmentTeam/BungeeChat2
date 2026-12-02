package dev.aura.bungeechat.event;

import dev.aura.bungeechat.platform.ChatPlayer;
import lombok.Data;

/**
 * Called when a player has left the proxy, it is not safe to call any methods that perform an
 * action on the passed player instance.
 *
 * <p>Used by BungeeChat internally to make sure people joining while they are online don't cause
 * issues.
 */
@Data
public class BungeeChatLeaveEvent {
  /** Player disconnecting. */
  private final ChatPlayer player;
}
