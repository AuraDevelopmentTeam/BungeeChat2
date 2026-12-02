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
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;

public class MOTDListener implements Listener {
  @EventHandler(priority = EventPriority.NORMAL)
  public void onPlayerJoin(BungeeChatJoinEvent e) {
    ChatPlayer player = e.getPlayer();

    if (!PermissionManager.hasPermission(player, Permission.MESSAGE_MOTD)) return;

    BungeeChatAccount bungeeChatAccount = BungeeChatAccountManager.getAccount(player).get();

    MessagesService.sendMessage(player, Format.MOTD.get(new BungeeChatContext(bungeeChatAccount)));
  }
}
