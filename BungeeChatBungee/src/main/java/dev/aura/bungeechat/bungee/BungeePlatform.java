package dev.aura.bungeechat.bungee;

import dev.aura.bungeechat.command.BaseCommand;
import dev.aura.bungeechat.hook.metrics.MetricManager;
import dev.aura.bungeechat.listener.CommandTabCompleteListener;
import dev.aura.bungeechat.platform.ChatPlatform;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.ChatServer;
import dev.aura.bungeechat.platform.ScheduledTask;
import java.io.File;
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
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.plugin.Plugin;

/** {@link ChatPlatform} for BungeeCord. */
@RequiredArgsConstructor
public class BungeePlatform implements ChatPlatform {
  private final Plugin plugin;

  @Getter
  private final CommandTabCompleteListener tabCompleteListener = new CommandTabCompleteListener();

  private final Map<BaseCommand, BungeeCommandAdapter> commands =
      Collections.synchronizedMap(new IdentityHashMap<>());

  // Always looked up again: unit tests replace the proxy instance
  private static ProxyServer proxy() {
    return ProxyServer.getInstance();
  }

  @Override
  public String getPlatformName() {
    return "BungeeCord";
  }

  @Override
  public Collection<? extends ChatPlayer> getPlayers() {
    return proxy().getPlayers().stream().map(BungeeSenders::wrap).collect(Collectors.toList());
  }

  @Override
  public Optional<ChatPlayer> getPlayer(UUID uuid) {
    return Optional.ofNullable(BungeeSenders.wrap(proxy().getPlayer(uuid)));
  }

  @Override
  public Map<String, ? extends ChatServer> getServers() {
    final Map<String, BungeeServer> servers = new LinkedHashMap<>();

    for (Map.Entry<String, ServerInfo> entry : proxy().getServers().entrySet()) {
      servers.put(entry.getKey(), BungeeServer.wrap(entry.getValue()));
    }

    return servers;
  }

  @Override
  public ChatSender getConsole() {
    return BungeeSenders.wrap(proxy().getConsole());
  }

  @Override
  public void broadcast(String message) {
    proxy().broadcast(TextComponent.fromLegacyText(message));
  }

  @Override
  public File getPluginsFolder() {
    return proxy().getPluginsFolder();
  }

  @Override
  public Logger getLogger() {
    return plugin.getLogger();
  }

  @Override
  public boolean isPluginLoaded(String name) {
    return proxy().getPluginManager().getPlugin(name) != null;
  }

  @Override
  public Optional<Object> getPluginInstance(String name) {
    return Optional.ofNullable(proxy().getPluginManager().getPlugin(name));
  }

  @Override
  public ScheduledTask runAsync(Runnable task) {
    return wrap(proxy().getScheduler().runAsync(plugin, task));
  }

  @Override
  public ScheduledTask schedule(Runnable task, long delay, TimeUnit unit) {
    return wrap(proxy().getScheduler().schedule(plugin, task, delay, unit));
  }

  @Override
  public ScheduledTask schedule(Runnable task, long delay, long period, TimeUnit unit) {
    return wrap(proxy().getScheduler().schedule(plugin, task, delay, period, unit));
  }

  @Override
  public void cancelAllTasks() {
    proxy().getScheduler().cancel(plugin);
  }

  @Override
  public void registerCommand(BaseCommand command) {
    final BungeeCommandAdapter adapter = new BungeeCommandAdapter(command);

    commands.put(command, adapter);
    proxy().getPluginManager().registerCommand(plugin, adapter);
  }

  @Override
  public void unregisterCommand(BaseCommand command) {
    final BungeeCommandAdapter adapter = commands.remove(command);

    if (adapter != null) proxy().getPluginManager().unregisterCommand(adapter);
  }

  @Override
  public void unregisterAllCommands() {
    proxy().getPluginManager().unregisterCommands(plugin);
    commands.clear();
  }

  @Override
  public void startMetrics() {
    MetricManager.sendMetrics(plugin);
  }

  @Override
  public void onBungeeChatEnabled() {
    tabCompleteListener.updateBungeeChatCommands();
  }

  @Override
  public Map<String, Object> readLegacyYamlConfig(File oldConfigFile) throws Exception {
    return BungeeLegacyConfigReader.read(oldConfigFile);
  }

  private static ScheduledTask wrap(net.md_5.bungee.api.scheduler.ScheduledTask task) {
    return task::cancel;
  }
}
