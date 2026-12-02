package dev.aura.bungeechat.velocity;

import com.google.common.collect.MapMaker;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import java.util.Map;
import lombok.experimental.UtilityClass;

/**
 * Wraps Velocity command sources into {@link ChatSender}s.
 *
 * <p>The same native object always gives the same wrapper: the core compares senders by identity.
 */
@UtilityClass
public class VelocitySenders {
  // Weak keys compare by identity. Players are removed explicitly when they disconnect.
  private static final Map<CommandSource, VelocitySender> wrappers =
      new MapMaker().weakKeys().makeMap();

  public static ChatSender wrap(CommandSource source) {
    if (source == null) return null;
    if (source instanceof Player) return wrap((Player) source);

    return wrappers.computeIfAbsent(source, VelocitySender::new);
  }

  public static ChatPlayer wrap(Player player) {
    if (player == null) return null;

    return (ChatPlayer)
        wrappers.computeIfAbsent(player, handle -> new VelocityPlayer((Player) handle));
  }

  /** Native object behind a wrapper, or {@code null} if it is not a Velocity sender. */
  public static CommandSource unwrap(ChatSender sender) {
    return (sender instanceof VelocitySender) ? ((VelocitySender) sender).getHandle() : null;
  }

  static void forget(CommandSource source) {
    wrappers.remove(source);
  }
}
