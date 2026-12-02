package dev.aura.bungeechat.event;

import dev.aura.bungeechat.platform.ChatSender;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * A chat message or a command typed by a player, before the proxy handles it.
 *
 * <p>Posted by the platform once per {@link EventPriority}; the platform applies {@link
 * #isCancelled()} to the native event afterwards.
 */
@Data
@AllArgsConstructor
public class ChatEvent implements Cancellable {
  private final ChatSender sender;
  private final String message;
  private boolean cancelled;
}
