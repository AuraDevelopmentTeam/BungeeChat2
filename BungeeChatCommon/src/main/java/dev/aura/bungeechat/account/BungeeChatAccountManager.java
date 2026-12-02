package dev.aura.bungeechat.account;

import dev.aura.bungeechat.api.account.AccountInfo;
import dev.aura.bungeechat.api.account.AccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.event.BungeeChatJoinEvent;
import dev.aura.bungeechat.event.BungeeChatLeaveEvent;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlatform;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.Platform;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

public class BungeeChatAccountManager extends AccountManager implements Listener {
  private static final ConcurrentMap<UUID, ChatSender> nativeObjects = new ConcurrentHashMap<>();
  private static final List<UUID> newPlayers = new LinkedList<>();

  public static Optional<BungeeChatAccount> getAccount(ChatSender player) {
    if (player instanceof ChatPlayer) return getAccount(((ChatPlayer) player).getUniqueId());
    else if (player == null) return Optional.empty();
    else return Optional.of(consoleAccount);
  }

  public static Optional<ChatSender> getCommandSender(UUID uuid) {
    return Optional.ofNullable(nativeObjects.get(uuid));
  }

  public static Optional<ChatSender> getCommandSender(BungeeChatAccount account) {
    return getCommandSender(account.getUniqueId());
  }

  public static List<BungeeChatAccount> getAccountsForPartialName(
      String partialName, ChatSender player) {
    List<BungeeChatAccount> accounts = getAccountsForPartialName(partialName);

    if (!PermissionManager.hasPermission(player, Permission.COMMAND_VANISH_VIEW)) {
      accounts =
          accounts.stream().filter(account -> !account.isVanished()).collect(Collectors.toList());
    }

    return accounts;
  }

  public static List<BungeeChatAccount> getAccountsForPartialName(
      String partialName, BungeeChatAccount account) {
    return getAccountsForPartialName(partialName, getCommandSenderFromAccount(account));
  }

  public static void loadAccount(UUID uuid) {
    AccountInfo loadedAccount = getAccountStorage().load(uuid);

    accounts.put(uuid, loadedAccount.getAccount());
    nativeObjects.put(uuid, getCommandSenderFromAccount(loadedAccount.getAccount()));

    if (loadedAccount.isForceSave()) {
      saveAccount(loadedAccount.getAccount());
    }

    if (loadedAccount.isNewAccount()) {
      newPlayers.add(loadedAccount.getAccount().getUniqueId());
    }
  }

  public static void unloadAccount(UUID uuid) {
    Optional<BungeeChatAccount> account = getAccount(uuid);

    account.ifPresent(acc -> {
      unloadAccount(acc);
      newPlayers.remove(acc.getUniqueId());
    });
  }

  public static void unloadAccount(BungeeChatAccount account) {
    AccountManager.unloadAccount(account);
    nativeObjects.remove(account.getUniqueId());
  }

  public static boolean isNew(UUID uuid) {
    return newPlayers.contains(uuid);
  }

  private static ChatSender getCommandSenderFromAccount(BungeeChatAccount account) {
    if (!Platform.isAvailable()) return new DummyConsole();

    final ChatPlatform platform = Platform.get();

    switch (account.getAccountType()) {
      case PLAYER:
        return platform.getPlayer(account.getUniqueId()).orElse(null);
      case CONSOLE:
      default:
        return platform.getConsole();
    }
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerConnect(BungeeChatJoinEvent event) {
    loadAccount(event.getPlayer().getUniqueId());
  }

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerDisconnect(BungeeChatLeaveEvent event) {
    unloadAccount(event.getPlayer().getUniqueId());
  }

  static {
    nativeObjects.put(consoleAccount.getUniqueId(), getCommandSenderFromAccount(consoleAccount));
  }

  private static class DummyConsole implements ChatSender {
    @Override
    public String getName() {
      return null;
    }

    @Override
    public void sendMessage(String message) {
      // Do nothing
    }

    @Override
    public boolean hasPermission(String permission) {
      return true;
    }
  }
}
