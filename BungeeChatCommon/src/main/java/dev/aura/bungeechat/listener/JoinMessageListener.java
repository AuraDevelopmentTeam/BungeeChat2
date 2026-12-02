package dev.aura.bungeechat.listener;

import dev.aura.bungeechat.event.BungeeChatJoinEvent;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;

public class JoinMessageListener implements Listener {
  @EventHandler(priority = EventPriority.HIGH)
  public void onPlayerJoin(BungeeChatJoinEvent e) {
    ChatPlayer player = e.getPlayer();

    if (!PermissionManager.hasPermission(player, Permission.MESSAGE_JOIN)) return;

    MessagesService.sendJoinMessage(player);
  }
}
