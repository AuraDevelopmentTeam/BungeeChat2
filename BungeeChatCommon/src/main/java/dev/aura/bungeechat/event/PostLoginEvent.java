package dev.aura.bungeechat.event;

import dev.aura.bungeechat.platform.ChatPlayer;
import lombok.Data;

/** A player has logged in, before being connected to a server. */
@Data
public class PostLoginEvent {
  private final ChatPlayer player;
}
