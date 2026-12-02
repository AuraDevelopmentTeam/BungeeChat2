package dev.aura.bungeechat.listener;

import dev.aura.bungeechat.event.BungeeChatServerSwitchEvent;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;

public class ServerSwitchListener implements Listener {
  @EventHandler
  public void onPlayerServerSwitch(BungeeChatServerSwitchEvent event) {
    ChatPlayer player = event.getPlayer();

    if (PermissionManager.hasPermission(player, Permission.MESSAGE_SWITCH)) {
      MessagesService.sendSwitchMessage(player, event.getFrom());
    }
  }
}
