package dev.aura.bungeechat.bungee;

import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.platform.ChatServer;
import java.util.function.Supplier;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.event.ServerSwitchEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

/**
 * Forwards the BungeeCord events BungeeChat needs to its own {@link EventBus}.
 *
 * <p>There is one handler per BungeeCord priority, each posting only to the BungeeChat handlers of
 * the same priority. BungeeChat handlers therefore run at exactly the same place among the other
 * plugins' handlers as when they were registered on BungeeCord directly.
 */
public class BungeeEventForwarder implements Listener {
  private static boolean useModernMethods = true;

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOWEST)
  public void onChatLowest(ChatEvent event) {
    forwardChat(event, EventPriority.LOWEST);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOWEST)
  public void onPostLoginLowest(PostLoginEvent event) {
    forward(
        () -> new dev.aura.bungeechat.event.PostLoginEvent(BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PostLoginEvent.class,
        EventPriority.LOWEST);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOWEST)
  public void onServerSwitchLowest(ServerSwitchEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.ServerSwitchEvent(
                BungeeSenders.wrap(event.getPlayer()), getFrom(event)),
        dev.aura.bungeechat.event.ServerSwitchEvent.class,
        EventPriority.LOWEST);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOWEST)
  public void onPlayerDisconnectLowest(PlayerDisconnectEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.PlayerDisconnectEvent(
                BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PlayerDisconnectEvent.class,
        EventPriority.LOWEST);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOW)
  public void onChatLow(ChatEvent event) {
    forwardChat(event, EventPriority.LOW);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOW)
  public void onPostLoginLow(PostLoginEvent event) {
    forward(
        () -> new dev.aura.bungeechat.event.PostLoginEvent(BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PostLoginEvent.class,
        EventPriority.LOW);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOW)
  public void onServerSwitchLow(ServerSwitchEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.ServerSwitchEvent(
                BungeeSenders.wrap(event.getPlayer()), getFrom(event)),
        dev.aura.bungeechat.event.ServerSwitchEvent.class,
        EventPriority.LOW);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.LOW)
  public void onPlayerDisconnectLow(PlayerDisconnectEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.PlayerDisconnectEvent(
                BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PlayerDisconnectEvent.class,
        EventPriority.LOW);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.NORMAL)
  public void onChatNormal(ChatEvent event) {
    forwardChat(event, EventPriority.NORMAL);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.NORMAL)
  public void onPostLoginNormal(PostLoginEvent event) {
    forward(
        () -> new dev.aura.bungeechat.event.PostLoginEvent(BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PostLoginEvent.class,
        EventPriority.NORMAL);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.NORMAL)
  public void onServerSwitchNormal(ServerSwitchEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.ServerSwitchEvent(
                BungeeSenders.wrap(event.getPlayer()), getFrom(event)),
        dev.aura.bungeechat.event.ServerSwitchEvent.class,
        EventPriority.NORMAL);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.NORMAL)
  public void onPlayerDisconnectNormal(PlayerDisconnectEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.PlayerDisconnectEvent(
                BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PlayerDisconnectEvent.class,
        EventPriority.NORMAL);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGH)
  public void onChatHigh(ChatEvent event) {
    forwardChat(event, EventPriority.HIGH);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGH)
  public void onPostLoginHigh(PostLoginEvent event) {
    forward(
        () -> new dev.aura.bungeechat.event.PostLoginEvent(BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PostLoginEvent.class,
        EventPriority.HIGH);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGH)
  public void onServerSwitchHigh(ServerSwitchEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.ServerSwitchEvent(
                BungeeSenders.wrap(event.getPlayer()), getFrom(event)),
        dev.aura.bungeechat.event.ServerSwitchEvent.class,
        EventPriority.HIGH);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGH)
  public void onPlayerDisconnectHigh(PlayerDisconnectEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.PlayerDisconnectEvent(
                BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PlayerDisconnectEvent.class,
        EventPriority.HIGH);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGHEST)
  public void onChatHighest(ChatEvent event) {
    forwardChat(event, EventPriority.HIGHEST);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGHEST)
  public void onPostLoginHighest(PostLoginEvent event) {
    forward(
        () -> new dev.aura.bungeechat.event.PostLoginEvent(BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PostLoginEvent.class,
        EventPriority.HIGHEST);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGHEST)
  public void onServerSwitchHighest(ServerSwitchEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.ServerSwitchEvent(
                BungeeSenders.wrap(event.getPlayer()), getFrom(event)),
        dev.aura.bungeechat.event.ServerSwitchEvent.class,
        EventPriority.HIGHEST);
  }

  @EventHandler(priority = net.md_5.bungee.event.EventPriority.HIGHEST)
  public void onPlayerDisconnectHighest(PlayerDisconnectEvent event) {
    forward(
        () ->
            new dev.aura.bungeechat.event.PlayerDisconnectEvent(
                BungeeSenders.wrap(event.getPlayer())),
        dev.aura.bungeechat.event.PlayerDisconnectEvent.class,
        EventPriority.HIGHEST);

    // Last BungeeChat handler for this player: drop the cached wrapper
    BungeeSenders.forget(event.getPlayer());
  }

  private static void forwardChat(ChatEvent event, EventPriority priority) {
    if (!(event.getSender() instanceof ProxiedPlayer)) return;
    if (!EventBus.hasHandlers(dev.aura.bungeechat.event.ChatEvent.class, priority)) return;

    final dev.aura.bungeechat.event.ChatEvent chatEvent =
        new dev.aura.bungeechat.event.ChatEvent(
            BungeeSenders.wrap((ProxiedPlayer) event.getSender()),
            event.getMessage(),
            event.isCancelled());

    EventBus.post(chatEvent, priority);
    event.setCancelled(chatEvent.isCancelled());
  }

  private static <E> void forward(Supplier<E> converter, Class<E> type, EventPriority priority) {
    if (!EventBus.hasHandlers(type, priority)) return;

    EventBus.post(converter.get(), priority);
  }

  private static ChatServer getFrom(ServerSwitchEvent event) {
    if (useModernMethods) {
      try {
        return BungeeServer.wrap(event.getFrom());
      } catch (NoSuchMethodError e) {
        // Old BungeeCord: if it fails once, never try again
        useModernMethods = false;
      }
    }

    return null;
  }
}
