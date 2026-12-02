package dev.aura.bungeechat.event;

import dev.aura.bungeechat.platform.ChatPlayer;
import lombok.Data;

/** A player left the proxy. */
@Data
public class PlayerDisconnectEvent {
  private final ChatPlayer player;
}
