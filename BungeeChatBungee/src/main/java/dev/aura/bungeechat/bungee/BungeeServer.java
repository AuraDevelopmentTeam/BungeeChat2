package dev.aura.bungeechat.bungee;

import dev.aura.bungeechat.platform.ChatServer;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.config.ServerInfo;

/** {@link ChatServer} backed by a BungeeCord {@link ServerInfo}. */
@RequiredArgsConstructor
@EqualsAndHashCode
class BungeeServer implements ChatServer {
  @Getter private final ServerInfo handle;

  static BungeeServer wrap(ServerInfo info) {
    return (info == null) ? null : new BungeeServer(info);
  }

  @Override
  public String getName() {
    return handle.getName();
  }

  @Override
  public String getAddress() {
    return handle.getSocketAddress().toString();
  }

  @Override
  public int getPlayerCount() {
    return handle.getPlayers().size();
  }

  @Override
  public String toString() {
    return getName();
  }
}
