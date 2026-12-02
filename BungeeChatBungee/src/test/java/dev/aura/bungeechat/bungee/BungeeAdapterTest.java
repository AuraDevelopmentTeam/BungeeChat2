package dev.aura.bungeechat.bungee;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import dev.aura.bungeechat.command.BaseCommand;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.ChatServer;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.UUID;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.Connection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import org.junit.After;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

public class BungeeAdapterTest {
  private final BungeeEventForwarder forwarder = new BungeeEventForwarder();

  @After
  public void clearEventBus() {
    EventBus.unregisterAll();
  }

  private static ProxiedPlayer mockPlayer() {
    final ProxiedPlayer player = Mockito.mock(ProxiedPlayer.class);
    Mockito.when(player.getUniqueId()).thenReturn(UUID.randomUUID());
    return player;
  }

  private static ServerInfo mockServer(String name) {
    final ServerInfo server = Mockito.mock(ServerInfo.class);
    Mockito.when(server.getName()).thenReturn(name);
    Mockito.when(server.getSocketAddress()).thenReturn(new InetSocketAddress("127.0.0.1", 25566));
    return server;
  }

  @Test
  public void sameNativeObjectGivesSameWrapper() {
    final ProxiedPlayer player = mockPlayer();
    final CommandSender console = Mockito.mock(CommandSender.class);

    assertSame(BungeeSenders.wrap(player), BungeeSenders.wrap(player));
    assertSame(BungeeSenders.wrap(player), BungeeSenders.wrap((CommandSender) player));
    assertNotSame(BungeeSenders.wrap(player), BungeeSenders.wrap(mockPlayer()));
    assertSame(BungeeSenders.wrap(console), BungeeSenders.wrap(console));
    assertFalse(BungeeSenders.wrap(console) instanceof ChatPlayer);
    assertSame(player, BungeeSenders.unwrap(BungeeSenders.wrap(player)));
    assertNull(BungeeSenders.wrap((ProxiedPlayer) null));
  }

  @Test
  public void playerDataComesFromBungee() {
    final ProxiedPlayer player = mockPlayer();
    final ServerInfo lobby = mockServer("lobby");
    final Server connection = Mockito.mock(Server.class);
    Mockito.when(connection.getInfo()).thenReturn(lobby);
    Mockito.when(player.getServer()).thenReturn(connection);
    Mockito.when(player.getDisplayName()).thenReturn("Display");
    Mockito.when(player.getPing()).thenReturn(42);
    Mockito.when(player.hasPermission("bungeechat.test")).thenReturn(true);

    final ChatPlayer wrapper = BungeeSenders.wrap(player);
    final ChatServer server = wrapper.getServer().get();

    assertEquals(player.getUniqueId(), wrapper.getUniqueId());
    assertEquals("Display", wrapper.getDisplayName());
    assertEquals(42, wrapper.getPing());
    assertTrue(wrapper.hasPermission("bungeechat.test"));
    assertFalse(wrapper.hasPermission("bungeechat.other"));
    assertEquals("lobby", server.getName());
    assertEquals(new InetSocketAddress("127.0.0.1", 25566).toString(), server.getAddress());
  }

  @Test
  public void playerWithoutServerUsesReconnectServer() {
    final ProxiedPlayer player = mockPlayer();
    final ServerInfo reconnect = mockServer("hub");
    Mockito.when(player.getReconnectServer()).thenReturn(reconnect);

    assertEquals("hub", BungeeSenders.wrap(player).getServer().get().getName());

    final ProxiedPlayer nowhere = mockPlayer();
    assertFalse(BungeeSenders.wrap(nowhere).getServer().isPresent());
  }

  @Test
  public void messagesAreSentAsLegacyText() {
    final ProxiedPlayer player = mockPlayer();
    final String message = "§aHello §lworld";

    BungeeSenders.wrap(player).sendMessage(message);

    final ArgumentCaptor<BaseComponent[]> sent = ArgumentCaptor.forClass(BaseComponent[].class);
    Mockito.verify(player).sendMessage(sent.capture());
    assertEquals(
        TextComponent.toLegacyText(TextComponent.fromLegacyText(message)),
        TextComponent.toLegacyText(sent.getValue()));
  }

  @Test
  public void chatIsForwardedOnlyAtTheHandlerPriority() {
    final CancellingListener listener = new CancellingListener();
    EventBus.register(listener);

    final ProxiedPlayer player = mockPlayer();
    final ChatEvent lowEvent = new ChatEvent(player, Mockito.mock(Connection.class), "hi");
    final ChatEvent highEvent = new ChatEvent(player, Mockito.mock(Connection.class), "hi");

    forwarder.onChatLow(lowEvent);
    forwarder.onChatHigh(highEvent);

    assertFalse("No BungeeChat handler at LOW", lowEvent.isCancelled());
    assertTrue("Cancelled by the HIGH handler", highEvent.isCancelled());
    assertEquals(1, listener.calls);
    assertSame(BungeeSenders.wrap(player), listener.lastSender);
  }

  @Test
  public void chatOfNonPlayersIsIgnored() {
    final CancellingListener listener = new CancellingListener();
    EventBus.register(listener);

    final ChatEvent event =
        new ChatEvent(Mockito.mock(Connection.class), Mockito.mock(Connection.class), "hi");

    forwarder.onChatHigh(event);

    assertFalse(event.isCancelled());
    assertEquals(0, listener.calls);
  }

  @Test
  public void alreadyCancelledChatStaysCancelled() {
    final ChatEvent event = new ChatEvent(mockPlayer(), Mockito.mock(Connection.class), "hi");
    event.setCancelled(true);
    EventBus.register(new CancellingListener());

    forwarder.onChatHigh(event);

    assertTrue(event.isCancelled());
  }

  @Test
  public void disconnectForgetsTheWrapper() {
    final ProxiedPlayer player = mockPlayer();
    final ChatPlayer before = BungeeSenders.wrap(player);

    forwarder.onPlayerDisconnectHighest(new PlayerDisconnectEvent(player));

    assertNotSame(before, BungeeSenders.wrap(player));
  }

  @Test
  public void commandAdapterDelegates() {
    final RecordingCommand command = new RecordingCommand();
    final BungeeCommandAdapter adapter = new BungeeCommandAdapter(command);
    final ProxiedPlayer player = mockPlayer();

    adapter.execute(player, new String[] {"a", "b"});

    assertEquals("test", adapter.getName());
    assertEquals("bungeechat.command.test", adapter.getPermission());
    assertEquals(Arrays.asList("t", "tt"), Arrays.asList(adapter.getAliases()));
    assertSame(BungeeSenders.wrap(player), command.sender);
    assertEquals(Arrays.asList("a", "b"), Arrays.asList(command.args));
  }

  public static class CancellingListener implements Listener {
    private int calls = 0;
    private ChatSender lastSender;

    @EventHandler(priority = EventPriority.HIGH)
    public void onChat(dev.aura.bungeechat.event.ChatEvent event) {
      if (event.isCancelled()) return;

      calls++;
      lastSender = event.getSender();
      event.setCancelled(true);
    }
  }

  private static class RecordingCommand extends BaseCommand {
    private ChatSender sender;
    private String[] args;

    RecordingCommand() {
      super("test", "bungeechat.command.test", new String[] {"t", "tt"});
    }

    @Override
    public void execute(ChatSender sender, String[] args) {
      this.sender = sender;
      this.args = args;
    }
  }
}
