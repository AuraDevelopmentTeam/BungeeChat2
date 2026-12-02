package dev.aura.bungeechat.velocity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.PluginDescription;
import com.velocitypowered.api.plugin.PluginManager;
import com.velocitypowered.api.proxy.ConsoleCommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import dev.aura.bungeechat.command.BaseCommand;
import dev.aura.bungeechat.event.ChatEvent;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import java.net.InetSocketAddress;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.slf4j.Logger;

public class VelocityAdapterTest {
  private ProxyServer proxy;
  private PluginManager pluginManager;
  private VelocityPlatform platform;
  private VelocityEventForwarder forwarder;

  @Before
  public void setup() {
    proxy = Mockito.mock(ProxyServer.class);
    pluginManager = Mockito.mock(PluginManager.class);
    Mockito.when(proxy.getPluginManager()).thenReturn(pluginManager);
    Mockito.when(pluginManager.getPlugins()).thenReturn(Collections.emptyList());

    platform =
        new VelocityPlatform(
            new Object(), proxy, Paths.get("plugins", "bungeechat"), Mockito.mock(Logger.class));
    forwarder = new VelocityEventForwarder(platform);
  }

  @After
  public void clearEventBus() {
    EventBus.unregisterAll();
  }

  private static Player mockPlayer(ProtocolVersion version) {
    final Player player = Mockito.mock(Player.class);
    Mockito.when(player.getUniqueId()).thenReturn(UUID.randomUUID());
    Mockito.when(player.getUsername()).thenReturn("Steve");
    Mockito.when(player.getProtocolVersion()).thenReturn(version);
    Mockito.when(player.getCurrentServer()).thenReturn(Optional.empty());
    return player;
  }

  private void installSignedVelocity() {
    final PluginContainer container = Mockito.mock(PluginContainer.class);
    final PluginDescription description = Mockito.mock(PluginDescription.class);
    Mockito.when(description.getId()).thenReturn("signedvelocity");
    Mockito.when(description.getName()).thenReturn(Optional.of("SignedVelocity"));
    Mockito.when(container.getDescription()).thenReturn(description);
    Mockito.when(pluginManager.getPlugins()).thenReturn(Collections.singletonList(container));
  }

  @Test
  public void sameNativeObjectGivesSameWrapper() {
    final Player player = mockPlayer(ProtocolVersion.MINECRAFT_1_21);
    final ConsoleCommandSource console = Mockito.mock(ConsoleCommandSource.class);

    assertSame(VelocitySenders.wrap(player), VelocitySenders.wrap(player));
    assertNotSame(
        VelocitySenders.wrap(player),
        VelocitySenders.wrap(mockPlayer(ProtocolVersion.MINECRAFT_1_21)));
    assertSame(VelocitySenders.wrap(console), VelocitySenders.wrap(console));
    assertFalse(VelocitySenders.wrap(console) instanceof ChatPlayer);
    assertEquals("CONSOLE", VelocitySenders.wrap(console).getName());
    assertEquals("Steve", VelocitySenders.wrap(player).getName());
    assertEquals("Steve", VelocitySenders.wrap(player).getDisplayName());
  }

  @Test
  public void playerServerComesFromCurrentConnection() {
    final Player player = mockPlayer(ProtocolVersion.MINECRAFT_1_21);
    final RegisteredServer lobby = Mockito.mock(RegisteredServer.class);
    final ServerConnection connection = Mockito.mock(ServerConnection.class);
    final InetSocketAddress address = new InetSocketAddress("127.0.0.1", 25566);
    Mockito.when(lobby.getServerInfo()).thenReturn(new ServerInfo("lobby", address));
    Mockito.when(connection.getServer()).thenReturn(lobby);
    Mockito.when(player.getCurrentServer()).thenReturn(Optional.of(connection));

    final ChatPlayer wrapper = VelocitySenders.wrap(player);

    assertEquals("lobby", wrapper.getServer().get().getName());
    assertEquals(address.toString(), wrapper.getServer().get().getAddress());
    assertFalse(
        VelocitySenders.wrap(mockPlayer(ProtocolVersion.MINECRAFT_1_21)).getServer().isPresent());
  }

  @Test
  public void messagesAreConvertedFromLegacyText() {
    final Player player = mockPlayer(ProtocolVersion.MINECRAFT_1_21);
    final String message = "§aHello §x§f§f§0§0§0§0world";

    VelocitySenders.wrap(player).sendMessage(message);

    final ArgumentCaptor<Component> sent = ArgumentCaptor.forClass(Component.class);
    Mockito.verify(player).sendMessage(sent.capture());

    final String back =
        LegacyComponentSerializer.builder()
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build()
            .serialize(sent.getValue());
    assertEquals(message, back);
  }

  @Test
  public void colorsAreStrippedForTheConsoleLog() {
    assertEquals("Version: 1.0", VelocityText.stripColors("§eVersion: §a1.0"));
  }

  @Test
  public void signedChatIsNeverCancelledWithoutSignedVelocity() {
    final CancellingListener listener = new CancellingListener();
    EventBus.register(listener);
    final Player modern = mockPlayer(ProtocolVersion.MINECRAFT_1_21);
    final PlayerChatEvent event = new PlayerChatEvent(modern, "hello");

    forwarder.onChat(event, EventPriority.HIGH);

    assertTrue("Velocity would kick the player", event.getResult().isAllowed());
    assertEquals(0, listener.calls);
    assertFalse(platform.canInterceptChat(VelocitySenders.wrap(modern)));
  }

  @Test
  public void unsignedChatOfOldClientsIsCancelled() {
    final CancellingListener listener = new CancellingListener();
    EventBus.register(listener);
    final Player old = mockPlayer(ProtocolVersion.MINECRAFT_1_18_2);
    final PlayerChatEvent low = new PlayerChatEvent(old, "hello");
    final PlayerChatEvent high = new PlayerChatEvent(old, "hello");

    forwarder.onChat(low, EventPriority.LOW);
    forwarder.onChat(high, EventPriority.HIGH);

    assertTrue("No BungeeChat handler at LOW", low.getResult().isAllowed());
    assertFalse("Cancelled by the HIGH handler", high.getResult().isAllowed());
    assertEquals(1, listener.calls);
  }

  @Test
  public void signedVelocityAllowsCancellingModernChat() {
    installSignedVelocity();
    EventBus.register(new CancellingListener());
    final PlayerChatEvent event =
        new PlayerChatEvent(mockPlayer(ProtocolVersion.MINECRAFT_1_21), "hello");

    forwarder.onChat(event, EventPriority.HIGH);

    assertFalse(event.getResult().isAllowed());
  }

  @Test
  public void disconnectForgetsTheWrapper() {
    final Player player = mockPlayer(ProtocolVersion.MINECRAFT_1_21);
    final ChatPlayer before = VelocitySenders.wrap(player);

    forwarder.onDisconnect(
        new DisconnectEvent(player, DisconnectEvent.LoginStatus.SUCCESSFUL_LOGIN),
        EventPriority.HIGHEST);

    assertNotSame(before, VelocitySenders.wrap(player));
  }

  @Test
  public void everyModuleRunsOnVelocity() {
    for (String module :
        Arrays.asList(
            "GlobalChat", "StaffChat", "Muting", "Vanish", "MOTD", "AntiSpam", "ChatLock")) {
      assertTrue(module, platform.isModuleSupported(module));
    }
  }

  private static CommandExecuteEvent commandEvent(
      Object source, String command, CommandExecuteEvent.SignedState state) {
    return new CommandExecuteEvent(
        (com.velocitypowered.api.command.CommandSource) source,
        command,
        new CommandExecuteEvent.InvocationInfo(state, CommandExecuteEvent.Source.PLAYER));
  }

  @Test
  public void commandsArePostedLikeBungeeCordChat() {
    final CancellingListener listener = new CancellingListener();
    EventBus.register(listener);
    final Player player = mockPlayer(ProtocolVersion.MINECRAFT_1_21);
    final CommandExecuteEvent event =
        commandEvent(player, "msg Steve hi", CommandExecuteEvent.SignedState.UNSIGNED);

    forwarder.onCommand(event, EventPriority.HIGH);

    assertEquals("/msg Steve hi", listener.lastMessage);
    assertFalse("Unsigned commands can be cancelled", event.getResult().isAllowed());
  }

  @Test
  public void signedCommandsAreNotCancelledWithoutSignedVelocity() {
    EventBus.register(new CancellingListener());
    final CommandExecuteEvent signed =
        commandEvent(
            mockPlayer(ProtocolVersion.MINECRAFT_1_21),
            "me waves",
            CommandExecuteEvent.SignedState.SIGNED_WITH_ARGS);

    forwarder.onCommand(signed, EventPriority.HIGH);

    assertTrue("Velocity would kick the player", signed.getResult().isAllowed());

    installSignedVelocity();
    final CommandExecuteEvent withPlugin =
        commandEvent(
            mockPlayer(ProtocolVersion.MINECRAFT_1_21),
            "me waves",
            CommandExecuteEvent.SignedState.SIGNED_WITH_ARGS);

    forwarder.onCommand(withPlugin, EventPriority.HIGH);

    assertFalse(withPlugin.getResult().isAllowed());
  }

  @Test
  public void consoleCommandsAreIgnored() {
    final CancellingListener listener = new CancellingListener();
    EventBus.register(listener);
    final CommandExecuteEvent event =
        commandEvent(
            Mockito.mock(ConsoleCommandSource.class),
            "alert hi",
            CommandExecuteEvent.SignedState.UNSUPPORTED);

    forwarder.onCommand(event, EventPriority.HIGH);

    assertTrue(event.getResult().isAllowed());
    assertEquals(0, listener.calls);
  }

  @Test
  public void pluginsAreFoundWithoutCase() {
    installSignedVelocity();

    assertTrue(platform.isPluginLoaded("SignedVelocity"));
    assertTrue(platform.isPluginLoaded("signedvelocity"));
    assertFalse(platform.isPluginLoaded("LuckPerms"));
  }

  @Test
  public void configLivesInPluginsBungeeChat() {
    assertEquals(Paths.get("plugins").toAbsolutePath().toFile(), platform.getPluginsFolder());
  }

  @Test
  public void commandAdapterDelegates() {
    final RecordingCommand command = new RecordingCommand();
    final VelocityCommandAdapter adapter = new VelocityCommandAdapter(command);
    final Player player = mockPlayer(ProtocolVersion.MINECRAFT_1_21);

    adapter.execute(invocation(player, "a", "b"));
    assertSame(VelocitySenders.wrap(player), command.sender);
    assertEquals(Arrays.asList("a", "b"), Arrays.asList(command.args));

    // "/test " gives no argument on Velocity but one empty argument on BungeeCord
    assertEquals(
        Collections.singletonList("1 argument(s): <>"), adapter.suggest(invocation(player)));
    assertEquals(
        Collections.singletonList("2 argument(s): <x> <>"),
        adapter.suggest(invocation(player, "x", "")));

    Mockito.when(player.hasPermission("bungeechat.command.test")).thenReturn(false);
    assertFalse(adapter.hasPermission(invocation(player)));
    Mockito.when(player.hasPermission("bungeechat.command.test")).thenReturn(true);
    assertTrue(adapter.hasPermission(invocation(player)));
  }

  private static SimpleCommand.Invocation invocation(Player player, String... args) {
    final SimpleCommand.Invocation invocation = Mockito.mock(SimpleCommand.Invocation.class);
    Mockito.when(invocation.source()).thenReturn(player);
    Mockito.when(invocation.arguments()).thenReturn(args);
    return invocation;
  }

  public static class CancellingListener implements Listener {
    private int calls = 0;
    private String lastMessage;

    @EventHandler(priority = EventPriority.HIGH)
    public void onChat(ChatEvent event) {
      if (event.isCancelled()) return;

      calls++;
      lastMessage = event.getMessage();
      event.setCancelled(true);
    }
  }

  private static class RecordingCommand extends BaseCommand {
    private ChatSender sender;
    private String[] args;

    RecordingCommand() {
      super("test", "bungeechat.command.test", new String[] {"t"});
    }

    @Override
    public void execute(ChatSender sender, String[] args) {
      this.sender = sender;
      this.args = args;
    }

    @Override
    public Collection<String> tabComplete(ChatSender sender, String[] args) {
      final StringBuilder description = new StringBuilder(args.length + " argument(s):");

      for (String arg : args) {
        description.append(" <").append(arg).append('>');
      }

      return Collections.singletonList(description.toString());
    }
  }
}
