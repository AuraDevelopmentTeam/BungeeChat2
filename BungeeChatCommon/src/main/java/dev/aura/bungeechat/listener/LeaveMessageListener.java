package dev.aura.bungeechat.listener;

import dev.aura.bungeechat.event.BungeeChatLeaveEvent;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;

public class LeaveMessageListener implements Listener {
  @EventHandler
  public void onPlayerLeave(BungeeChatLeaveEvent e) {
    ChatPlayer player = e.getPlayer();

    if (!PermissionManager.hasPermission(player, Permission.MESSAGE_LEAVE)) return;

    MessagesService.sendLeaveMessage(player);
  }
}
