package dev.aura.bungeechat.velocity;

import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import dev.aura.bungeechat.command.BaseCommand;
import dev.aura.bungeechat.platform.ChatPlatform;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.ChatServer;
import dev.aura.bungeechat.platform.ScheduledTask;
import dev.aura.bungeechat.util.LoggerHelper;
import java.io.File;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import lombok.Getter;

/** {@link ChatPlatform} for Velocity. */
public class VelocityPlatform implements ChatPlatform {
  /** Plugin that lets proxies cancel signed chat without kicking the player (proxy + backends). */
  public static final String SIGNED_VELOCITY = "SignedVelocity";

  private final Object plugin;
  private final ProxyServer proxy;
  private final Path dataDirectory;
  @Getter private final Logger logger;
  private final Map<BaseCommand, CommandMeta> commands =
      Collections.synchronizedMap(new IdentityHashMap<>());

  public VelocityPlatform(
      Object plugin, ProxyServer proxy, Path dataDirectory, org.slf4j.Logger logger) {
    this.plugin = plugin;
    this.proxy = proxy;
    this.dataDirectory = dataDirectory;
    this.logger = new VelocityLogger(logger);
  }

  @Override
  public String getPlatformName() {
    return "Velocity";
  }

  @Override
  public Collection<? extends ChatPlayer> getPlayers() {
    return proxy.getAllPlayers().stream().map(VelocitySenders::wrap).collect(Collectors.toList());
  }

  @Override
  public Optional<ChatPlayer> getPlayer(UUID uuid) {
    return proxy.getPlayer(uuid).map(VelocitySenders::wrap);
  }

  @Override
  public Map<String, ? extends ChatServer> getServers() {
    final Map<String, VelocityServer> servers = new LinkedHashMap<>();

    for (RegisteredServer server : proxy.getAllServers()) {
      servers.put(server.getServerInfo().getName(), new VelocityServer(server));
    }

    return servers;
  }

  @Override
  public ChatSender getConsole() {
    return VelocitySenders.wrap(proxy.getConsoleCommandSource());
  }

  @Override
  public void broadcast(String message) {
    getConsole().sendMessage(message);

    for (Player player : proxy.getAllPlayers()) {
      VelocitySenders.wrap(player).sendMessage(message);
    }
  }

  /** The parent of Velocity's data folder, so the config lives in plugins/BungeeChat. */
  @Override
  public File getPluginsFolder() {
    Path dataFolder = dataDirectory.toAbsolutePath();
    Path pluginsFolder = dataFolder.getParent();
    return (pluginsFolder == null ? dataFolder : pluginsFolder).toFile();
  }

  @Override
  public boolean isPluginLoaded(String name) {
    return findPlugin(name).isPresent();
  }

  @Override
  public Optional<Object> getPluginInstance(String name) {
    return findPlugin(name).flatMap(container -> container.getInstance().map(Object.class::cast));
  }

  /** Velocity plugin ids are lower case: compare ids and names without case. */
  private Optional<PluginContainer> findPlugin(String name) {
    return proxy.getPluginManager().getPlugins().stream()
        .filter(container ->
            name.equalsIgnoreCase(container.getDescription().getId())
                || container.getDescription().getName().map(name::equalsIgnoreCase).orElse(false))
        .findAny();
  }

  @Override
  public ScheduledTask runAsync(Runnable task) {
    return wrap(proxy.getScheduler().buildTask(plugin, task).schedule());
  }

  @Override
  public ScheduledTask schedule(Runnable task, long delay, TimeUnit unit) {
    return wrap(proxy.getScheduler().buildTask(plugin, task).delay(delay, unit).schedule());
  }

  @Override
  public ScheduledTask schedule(Runnable task, long delay, long period, TimeUnit unit) {
    return wrap(
        proxy
            .getScheduler()
            .buildTask(plugin, task)
            .delay(delay, unit)
            .repeat(period, unit)
            .schedule());
  }

  @Override
  public void cancelAllTasks() {
    proxy
        .getScheduler()
        .tasksByPlugin(plugin)
        .forEach(com.velocitypowered.api.scheduler.ScheduledTask::cancel);
  }

  @Override
  public void registerCommand(BaseCommand command) {
    final CommandMeta meta =
        proxy
            .getCommandManager()
            .metaBuilder(command.getName())
            .aliases(command.getAliases())
            .plugin(plugin)
            .build();

    commands.put(command, meta);
    proxy.getCommandManager().register(meta, new VelocityCommandAdapter(command));
  }

  @Override
  public void unregisterCommand(BaseCommand command) {
    final CommandMeta meta = commands.remove(command);

    if (meta != null) proxy.getCommandManager().unregister(meta);
  }

  @Override
  public void unregisterAllCommands() {
    synchronized (commands) {
      commands.values().forEach(proxy.getCommandManager()::unregister);
      commands.clear();
    }
  }

  /**
   * Velocity kicks 1.19.1+ players whose signed chat is cancelled. So BungeeChat only touches the
   * chat of older clients, unless SignedVelocity is installed (it cancels on the backend instead).
   */
  @Override
  public boolean canInterceptChat(ChatPlayer player) {
    if (isPluginLoaded(SIGNED_VELOCITY)) return true;

    final Object handle = VelocitySenders.unwrap(player);

    return (handle instanceof Player)
        && (((Player) handle).getProtocolVersion().compareTo(ProtocolVersion.MINECRAFT_1_19_1) < 0);
  }

  /**
   * Velocity kicks the player when a command with signed arguments (like {@code /me} or the vanilla
   * {@code /tell}) is cancelled, unless SignedVelocity is installed. BungeeChat's own commands are
   * never signed.
   */
  public boolean canDenyCommand(CommandExecuteEvent event) {
    if (isPluginLoaded(SIGNED_VELOCITY)) return true;

    switch (event.getInvocationInfo().signedState()) {
      case UNSIGNED:
      case SIGNED_WITHOUT_ARGS:
        return true;
      case UNSUPPORTED:
        // Clients older than 1.19 sign nothing
        return (event.getCommandSource() instanceof Player)
            && (((Player) event.getCommandSource())
                    .getProtocolVersion()
                    .compareTo(ProtocolVersion.MINECRAFT_1_19)
                < 0);
      case SIGNED_WITH_ARGS:
      default:
        return false;
    }
  }

  @Override
  public void onBungeeChatEnabled() {
    if (!isPluginLoaded(SIGNED_VELOCITY)) {
      LoggerHelper.warning(
          "SignedVelocity is not installed: the chat of 1.19.1+ players and their signed commands"
              + " cannot be cancelled (Velocity would kick them). Channels, chat symbols, local"
              + " chat, mute and chat lock only work fully with SignedVelocity on the proxy and on"
              + " every server: https://modrinth.com/plugin/signedvelocity");
    }
  }

  private static ScheduledTask wrap(com.velocitypowered.api.scheduler.ScheduledTask task) {
    return task::cancel;
  }
}
