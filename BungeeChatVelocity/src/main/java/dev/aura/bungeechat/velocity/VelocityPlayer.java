package dev.aura.bungeechat.velocity;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatServer;
import java.util.Optional;
import java.util.UUID;

/** {@link ChatPlayer} backed by a Velocity {@link Player}. */
class VelocityPlayer extends VelocitySender implements ChatPlayer {
  VelocityPlayer(Player handle) {
    super(handle);
  }

  @Override
  public Player getHandle() {
    return (Player) super.getHandle();
  }

  @Override
  public String getName() {
    return getHandle().getUsername();
  }

  /** Velocity has no display names: the backend servers handle them. */
  @Override
  public String getDisplayName() {
    return getHandle().getUsername();
  }

  @Override
  public UUID getUniqueId() {
    return getHandle().getUniqueId();
  }

  @Override
  public int getPing() {
    return (int) Math.max(0, Math.min(Integer.MAX_VALUE, getHandle().getPing()));
  }

  @Override
  public boolean isConnected() {
    return getHandle().isActive();
  }

  @Override
  public Optional<ChatServer> getServer() {
    return getHandle().getCurrentServer().map(ServerConnection::getServer).map(VelocityServer::new);
  }
}
