package dev.aura.bungeechat.listener;

import com.typesafe.config.Config;
import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.api.enums.ChannelType;
import dev.aura.bungeechat.api.utils.ChatUtils;
import dev.aura.bungeechat.event.ChatEvent;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.module.BungeeChatModuleManager;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;

public class StaffChatListener implements Listener {
  private final boolean passToBackendServer =
      BungeeChatModuleManager.STAFF_CHAT_MODULE
          .getModuleSection()
          .getBoolean("passToBackendServer");
  private final Config symbolSection =
      BungeeChatModuleManager.STAFF_CHAT_MODULE.getModuleSection().getConfig("symbol");

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerChat(ChatEvent e) {
    if (e.isCancelled()) return;
    if (!(e.getSender() instanceof ChatPlayer)) return;

    ChatPlayer sender = (ChatPlayer) e.getSender();
    String message = e.getMessage();
    BungeeChatAccount account = BungeeChatAccountManager.getAccount(sender).get();

    if (ChatUtils.isCommand(message)) return;

    if (symbolSection.getBoolean("enabled")) {
      String symbol = symbolSection.getString("symbol");

      if (message.startsWith(symbol) && !symbol.equals("/")) {
        final boolean ignoreWithoutPermissions =
            symbolSection.getBoolean("ignoreWithoutPermissions");

        if (!(PermissionManager.hasPermission(
            sender, Permission.COMMAND_STAFFCHAT, !ignoreWithoutPermissions))) {
          e.setCancelled(!ignoreWithoutPermissions);
          return;
        }

        if (message.equals(symbol)) {
          MessagesService.sendMessage(sender, Messages.MESSAGE_BLANK.get());
          e.setCancelled(true);
          return;
        }

        e.setCancelled(!passToBackendServer);
        MessagesService.sendStaffMessage(sender, message.substring(1));
      }
    }

    if (account.getChannelType() == ChannelType.STAFF) {
      e.setCancelled(!passToBackendServer);
      MessagesService.sendStaffMessage(sender, message);
    }
  }
}
