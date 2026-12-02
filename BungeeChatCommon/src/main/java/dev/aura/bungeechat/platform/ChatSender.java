package dev.aura.bungeechat.platform;

/**
 * Anything that can send commands or receive messages: a player or the console.
 *
 * <p>Platform modules wrap their native objects (BungeeCord {@code ChatSender}, Velocity {@code
 * CommandSource}) into this interface. A platform must always return the same wrapper instance for
 * the same native object, as the core compares senders by identity.
 */
public interface ChatSender {
  /** Name of the sender. The console may return {@code null}. */
  String getName();

  boolean hasPermission(String permission);

  /**
   * Sends a message to this sender.
   *
   * @param message legacy formatted text, using {@code §} color codes
   */
  void sendMessage(String message);
}
