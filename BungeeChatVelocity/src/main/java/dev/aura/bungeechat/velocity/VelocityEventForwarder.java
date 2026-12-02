package dev.aura.bungeechat.velocity;

import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import dev.aura.bungeechat.event.ChatEvent;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.PlayerDisconnectEvent;
import dev.aura.bungeechat.event.PostLoginEvent;
import dev.aura.bungeechat.event.ServerSwitchEvent;
import dev.aura.bungeechat.platform.ChatPlatform;
import dev.aura.bungeechat.platform.ChatPlayer;
import java.util.EnumMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;

/**
 * Forwards the Velocity events BungeeChat needs to its own {@link EventBus}.
 *
 * <p>Each BungeeChat priority maps to a Velocity priority, so BungeeChat handlers keep their place
 * among the other plugins' handlers:
 *
 * <ul>
 *   <li>chat: {@link PlayerChatEvent}, only for players whose chat may be cancelled (see {@link
 *       ChatPlatform#canInterceptChat(ChatPlayer)})
 *   <li>commands: {@link CommandExecuteEvent}, posted as a chat message starting with {@code /}
 *       like BungeeCord does; cancelled only when Velocity allows it
 *   <li>login: {@link com.velocitypowered.api.event.connection.PostLoginEvent}
 *   <li>server switch (first server included): {@link ServerPostConnectEvent}
 *   <li>disconnect: {@link DisconnectEvent}
 * </ul>
 */
@RequiredArgsConstructor
public class VelocityEventForwarder {
  // Velocity runs higher priorities first. Same values as PostOrder FIRST, EARLY, NORMAL, LATE,
  // LAST
  private static final Map<EventPriority, Short> ORDERS = new EnumMap<>(EventPriority.class);

  static {
    ORDERS.put(EventPriority.LOWEST, (short) 32766);
    ORDERS.put(EventPriority.LOW, (short) 16383);
    ORDERS.put(EventPriority.NORMAL, (short) 0);
    ORDERS.put(EventPriority.HIGH, (short) -16384);
    ORDERS.put(EventPriority.HIGHEST, (short) -32767);
  }

  private final VelocityPlatform platform;

  public void register(Object plugin, EventManager events) {
    for (EventPriority priority : EventPriority.values()) {
      final short order = ORDERS.get(priority);

      events.register(plugin, PlayerChatEvent.class, order, event -> onChat(event, priority));
      events.register(
          plugin, CommandExecuteEvent.class, order, event -> onCommand(event, priority));
      events.register(
          plugin,
          com.velocitypowered.api.event.connection.PostLoginEvent.class,
          order,
          event -> onPostLogin(event, priority));
      events.register(
          plugin,
          ServerPostConnectEvent.class,
          order,
          event -> onServerPostConnect(event, priority));
      events.register(plugin, DisconnectEvent.class, order, event -> onDisconnect(event, priority));
    }
  }

  @SuppressWarnings("deprecation") // setResult is deprecated because of signed chat, see below
  void onChat(PlayerChatEvent event, EventPriority priority) {
    if (!EventBus.hasHandlers(ChatEvent.class, priority)) return;

    final ChatPlayer player = VelocitySenders.wrap(event.getPlayer());

    // Cancelling a signed message would kick the player: leave that chat to the backend server
    if (!platform.canInterceptChat(player)) return;

    final boolean wasCancelled = !event.getResult().isAllowed();
    final ChatEvent chatEvent = new ChatEvent(player, event.getMessage(), wasCancelled);

    EventBus.post(chatEvent, priority);

    if (chatEvent.isCancelled() != wasCancelled) {
      event.setResult(
          chatEvent.isCancelled()
              ? PlayerChatEvent.ChatResult.denied()
              : PlayerChatEvent.ChatResult.allowed());
    }
  }

  /** BungeeCord sends commands through its chat event: BungeeChat expects them there. */
  void onCommand(CommandExecuteEvent event, EventPriority priority) {
    if (!(event.getCommandSource() instanceof Player)) return;
    if (!EventBus.hasHandlers(ChatEvent.class, priority)) return;

    final boolean wasCancelled = !event.getResult().isAllowed();
    final ChatEvent chatEvent =
        new ChatEvent(
            VelocitySenders.wrap((Player) event.getCommandSource()),
            '/' + event.getCommand(),
            wasCancelled);

    EventBus.post(chatEvent, priority);

    // BungeeChat handlers only ever cancel. A signed command can't be (Velocity kicks).
    if (chatEvent.isCancelled() && !wasCancelled && platform.canDenyCommand(event)) {
      event.setResult(CommandExecuteEvent.CommandResult.denied());
    }
  }

  void onPostLogin(
      com.velocitypowered.api.event.connection.PostLoginEvent event, EventPriority priority) {
    if (!EventBus.hasHandlers(PostLoginEvent.class, priority)) return;

    EventBus.post(new PostLoginEvent(VelocitySenders.wrap(event.getPlayer())), priority);
  }

  void onServerPostConnect(ServerPostConnectEvent event, EventPriority priority) {
    if (!EventBus.hasHandlers(ServerSwitchEvent.class, priority)) return;

    final Player player = event.getPlayer();

    EventBus.post(
        new ServerSwitchEvent(
            VelocitySenders.wrap(player),
            (event.getPreviousServer() == null)
                ? null
                : new VelocityServer(event.getPreviousServer())),
        priority);
  }

  void onDisconnect(DisconnectEvent event, EventPriority priority) {
    if (EventBus.hasHandlers(PlayerDisconnectEvent.class, priority)) {
      EventBus.post(new PlayerDisconnectEvent(VelocitySenders.wrap(event.getPlayer())), priority);
    }

    // Last BungeeChat handler for this player: drop the cached wrapper
    if (priority == EventPriority.HIGHEST) {
      VelocitySenders.forget(event.getPlayer());
    }
  }
}
