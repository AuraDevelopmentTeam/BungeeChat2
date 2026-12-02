package dev.aura.bungeechat.account;

import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatServer;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

/** Stands in for a player that is not online (accounts loaded from storage). */
@RequiredArgsConstructor
public class OfflinePlayer implements ChatPlayer {
  private final UUID uuid;

  @Override
  public UUID getUniqueId() {
    return uuid;
  }

  @Override
  public String getName() {
    return "Dummy";
  }

  @Override
  public String getDisplayName() {
    return "";
  }

  @Override
  public int getPing() {
    return 0;
  }

  @Override
  public boolean isConnected() {
    return false;
  }

  @Override
  public Optional<ChatServer> getServer() {
    return Optional.empty();
  }

  @Override
  public boolean hasPermission(String permission) {
    return false;
  }

  @Override
  public void sendMessage(String message) {
    // Nobody to send it to
  }
}
