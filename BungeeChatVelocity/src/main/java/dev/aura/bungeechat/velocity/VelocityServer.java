package dev.aura.bungeechat.velocity;

import com.velocitypowered.api.proxy.server.RegisteredServer;
import dev.aura.bungeechat.platform.ChatServer;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** {@link ChatServer} backed by a Velocity {@link RegisteredServer}. */
@RequiredArgsConstructor
@EqualsAndHashCode
class VelocityServer implements ChatServer {
  @Getter private final RegisteredServer handle;

  @Override
  public String getName() {
    return handle.getServerInfo().getName();
  }

  @Override
  public String getAddress() {
    return handle.getServerInfo().getAddress().toString();
  }

  @Override
  public int getPlayerCount() {
    return handle.getPlayersConnected().size();
  }

  @Override
  public String toString() {
    return getName();
  }
}
