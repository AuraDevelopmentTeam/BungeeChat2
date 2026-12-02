package dev.aura.bungeechat.listener;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.api.placeholder.BungeeChatContext;
import dev.aura.bungeechat.event.BungeeChatJoinEvent;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.message.Format;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.platform.ChatPlayer;

public class WelcomeMessageListener implements Listener {
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerJoin(BungeeChatJoinEvent e) {
    ChatPlayer player = e.getPlayer();

    BungeeChatAccount bungeeChatAccount = BungeeChatAccountManager.getAccount(player).get();

    if (!BungeeChatAccountManager.isNew(bungeeChatAccount.getUniqueId())) return;

    MessagesService.sendToMatchingPlayers(
        Format.WELCOME_MESSAGE.get(new BungeeChatContext(bungeeChatAccount)));
  }
}
