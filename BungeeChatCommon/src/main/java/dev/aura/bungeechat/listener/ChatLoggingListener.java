package dev.aura.bungeechat.listener;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.api.utils.ChatUtils;
import dev.aura.bungeechat.chatlog.ChatLoggingManager;
import dev.aura.bungeechat.event.ChatEvent;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.platform.ChatPlayer;

public class ChatLoggingListener implements Listener {
  @EventHandler(priority = EventPriority.LOW)
  public void onPlayerChat(ChatEvent e) {
    if (e.isCancelled()) return;
    if (!(e.getSender() instanceof ChatPlayer)) return;

    BungeeChatAccount sender =
        BungeeChatAccountManager.getAccount((ChatPlayer) e.getSender()).get();
    String message = e.getMessage();

    if (ChatUtils.isCommand(message)) {
      ChatLoggingManager.logCommand(sender, message);
    }
  }
}
