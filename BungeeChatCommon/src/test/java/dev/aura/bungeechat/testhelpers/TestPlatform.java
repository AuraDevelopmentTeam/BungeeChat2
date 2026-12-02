package dev.aura.bungeechat.testhelpers;

import dev.aura.bungeechat.command.BaseCommand;
import dev.aura.bungeechat.platform.ChatPlatform;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.ChatServer;
import dev.aura.bungeechat.platform.ScheduledTask;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import lombok.Getter;
import lombok.Setter;

/** Minimal {@link ChatPlatform} for unit tests: no proxy, nothing is scheduled. */
@Getter
@Setter
public class TestPlatform implements ChatPlatform {
  private final File pluginsFolder =
      new File(System.getProperty("java.io.tmpdir"), "BungeeChatTest/" + UUID.randomUUID());
  private final Logger logger = Logger.getLogger("TestPlatform");
  private final List<ChatPlayer> players = new ArrayList<>();
  private Map<String, ChatServer> servers = new LinkedHashMap<>();
  private ChatSender console;

  @Override
  public String getPlatformName() {
    return "Test";
  }

  @Override
  public Collection<? extends ChatPlayer> getPlayers() {
    return players;
  }

  @Override
  public Optional<ChatPlayer> getPlayer(UUID uuid) {
    return players.stream().filter(player -> uuid.equals(player.getUniqueId())).findAny();
  }

  @Override
  public void broadcast(String message) {
    players.forEach(player -> player.sendMessage(message));
  }

  @Override
  public boolean isPluginLoaded(String name) {
    return false;
  }

  @Override
  public Optional<Object> getPluginInstance(String name) {
    return Optional.empty();
  }

  @Override
  public ScheduledTask runAsync(Runnable task) {
    return () -> {};
  }

  @Override
  public ScheduledTask schedule(Runnable task, long delay, TimeUnit unit) {
    return () -> {};
  }

  @Override
  public ScheduledTask schedule(Runnable task, long delay, long period, TimeUnit unit) {
    return () -> {};
  }

  @Override
  public void cancelAllTasks() {
    // Nothing is scheduled
  }

  @Override
  public void registerCommand(BaseCommand command) {
    // No proxy to register on
  }

  @Override
  public void unregisterCommand(BaseCommand command) {
    // No proxy to register on
  }

  @Override
  public void unregisterAllCommands() {
    // No proxy to register on
  }
}
