package dev.aura.bungeechat.bungee;

import com.google.common.collect.MapMaker;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import java.util.Map;
import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;

/**
 * Wraps BungeeCord senders into {@link ChatSender}s.
 *
 * <p>The same native object always gives the same wrapper: the core compares senders by identity
 * (reply targets, "is this yourself" checks, primary connections).
 */
@UtilityClass
public class BungeeSenders {
  // Weak keys compare by identity. Players are removed explicitly when they disconnect.
  private static final Map<CommandSender, BungeeSender> wrappers =
      new MapMaker().weakKeys().makeMap();

  public static ChatSender wrap(CommandSender sender) {
    if (sender == null) return null;
    if (sender instanceof ProxiedPlayer) return wrap((ProxiedPlayer) sender);

    return wrappers.computeIfAbsent(sender, BungeeSender::new);
  }

  public static ChatPlayer wrap(ProxiedPlayer player) {
    if (player == null) return null;

    return (ChatPlayer)
        wrappers.computeIfAbsent(player, handle -> new BungeePlayer((ProxiedPlayer) handle));
  }

  /** Native object behind a wrapper, or {@code null} if it is not a BungeeCord sender. */
  public static CommandSender unwrap(ChatSender sender) {
    return (sender instanceof BungeeSender) ? ((BungeeSender) sender).getHandle() : null;
  }

  static void forget(CommandSender sender) {
    wrappers.remove(sender);
  }
}
