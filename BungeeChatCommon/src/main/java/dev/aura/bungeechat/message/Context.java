package dev.aura.bungeechat.message;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.AccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.api.placeholder.BungeeChatContext;
import dev.aura.bungeechat.platform.ChatSender;
import java.util.UUID;

public class Context extends BungeeChatContext {
  public Context() {
    super();
  }

  public Context(BungeeChatAccount player) {
    super(player);
  }

  public Context(BungeeChatAccount sender, BungeeChatAccount target) {
    super(sender, target);
  }

  public Context(UUID sender) {
    super(AccountManager.getAccount(sender).get());
  }

  public Context(UUID sender, UUID target) {
    super(AccountManager.getAccount(sender).get(), AccountManager.getAccount(target).get());
  }

  public Context(ChatSender sender) {
    super(BungeeChatAccountManager.getAccount(sender).get());
  }

  public Context(ChatSender player, String message) {
    this(player);

    setMessage(message);
  }

  public Context(ChatSender player, String message, String server) {
    this(player, message);

    setServer(server);
  }

  public Context(ChatSender sender, ChatSender target) {
    super(
        BungeeChatAccountManager.getAccount(sender).get(),
        BungeeChatAccountManager.getAccount(target).get());
  }

  public Context(ChatSender sender, ChatSender target, String message) {
    this(sender, target);

    setMessage(message);
  }
}
