package dev.aura.bungeechat.platform;

import dev.aura.bungeechat.command.BaseCommand;
import java.io.File;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * Everything the core of BungeeChat needs from the proxy it runs on.
 *
 * <p>Implemented once per platform (BungeeCord, Velocity). The core never talks to the proxy API
 * directly.
 */
public interface ChatPlatform {
  /** Human readable name of the proxy software, for example {@code BungeeCord}. */
  String getPlatformName();

  Collection<? extends ChatPlayer> getPlayers();

  Optional<ChatPlayer> getPlayer(UUID uuid);

  /** All servers, keyed by their name. */
  Map<String, ? extends ChatServer> getServers();

  ChatSender getConsole();

  /** Sends a message to every player and to the console. */
  void broadcast(String message);

  /** The folder that contains the plugin folders (BungeeChat uses {@code <folder>/BungeeChat}). */
  File getPluginsFolder();

  Logger getLogger();

  /** Checks if a plugin is installed. The name is compared without case. */
  boolean isPluginLoaded(String name);

  /** The main instance of another plugin, if it is installed. */
  Optional<Object> getPluginInstance(String name);

  ScheduledTask runAsync(Runnable task);

  ScheduledTask schedule(Runnable task, long delay, TimeUnit unit);

  ScheduledTask schedule(Runnable task, long delay, long period, TimeUnit unit);

  /** Cancels every task BungeeChat scheduled. */
  void cancelAllTasks();

  void registerCommand(BaseCommand command);

  void unregisterCommand(BaseCommand command);

  /** Unregisters every command BungeeChat registered. */
  void unregisterAllCommands();

  /**
   * Checks if a module can run on this platform. Unsupported modules stay disabled whatever the
   * config says.
   */
  default boolean isModuleSupported(String moduleName) {
    return true;
  }

  /**
   * Checks if BungeeChat may cancel this player's chat messages, which channels and chat symbols
   * need. Velocity kicks 1.19.1+ players whose signed chat messages are cancelled.
   */
  default boolean canInterceptChat(ChatPlayer player) {
    return true;
  }

  /** Starts the bStats metrics, if the platform supports them. */
  default void startMetrics() {
    // Nothing by default
  }

  /** Called at the end of every (re)load of BungeeChat. */
  default void onBungeeChatEnabled() {
    // Nothing by default
  }

  /**
   * Reads an old YAML config (BungeeChat 1.x {@code config.yml}) and converts it to the values of
   * the current HOCON config.
   *
   * @throws UnsupportedOperationException if the platform never had YAML configs
   */
  default Map<String, Object> readLegacyYamlConfig(File oldConfigFile) throws Exception {
    throw new UnsupportedOperationException("Old YAML configs can only be migrated on BungeeCord");
  }
}
