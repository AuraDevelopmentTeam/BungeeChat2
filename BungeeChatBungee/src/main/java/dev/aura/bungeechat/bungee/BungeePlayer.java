package dev.aura.bungeechat.bungee;

import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatServer;
import java.util.Optional;
import java.util.UUID;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

/** {@link ChatPlayer} backed by a BungeeCord {@link ProxiedPlayer}. */
class BungeePlayer extends BungeeSender implements ChatPlayer {
  BungeePlayer(ProxiedPlayer handle) {
    super(handle);
  }

  @Override
  public ProxiedPlayer getHandle() {
    return (ProxiedPlayer) super.getHandle();
  }

  @Override
  public UUID getUniqueId() {
    return getHandle().getUniqueId();
  }

  @Override
  public String getDisplayName() {
    return getHandle().getDisplayName();
  }

  @Override
  public int getPing() {
    return getHandle().getPing();
  }

  @Override
  public boolean isConnected() {
    return getHandle().isConnected();
  }

  @Override
  public Optional<ChatServer> getServer() {
    final ProxiedPlayer player = getHandle();
    final Server server = player.getServer();
    final ServerInfo info = (server == null) ? player.getReconnectServer() : server.getInfo();

    return Optional.ofNullable(BungeeServer.wrap(info));
  }
}
