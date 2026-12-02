package dev.aura.bungeechat.platform;

/** A backend server known by the proxy. */
public interface ChatServer {
  String getName();

  /** Address of the server, formatted like {@link java.net.SocketAddress#toString()}. */
  String getAddress();

  int getPlayerCount();
}
