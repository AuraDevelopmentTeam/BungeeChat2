package dev.aura.bungeechat.listener;

import dev.aura.bungeechat.api.account.AccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.api.enums.ChannelType;
import dev.aura.bungeechat.api.module.ModuleManager;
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

public class ChannelTypeCorrectorListener implements Listener {
  @EventHandler(priority = EventPriority.LOW)
  public void onPlayerChat(ChatEvent e) {
    if (e.isCancelled()) return;
    if (ChatUtils.isCommand(e.getMessage())) return;
    if (!BungeeChatModuleManager.GLOBAL_CHAT_MODULE.isEnabled()
        && !BungeeChatModuleManager.LOCAL_CHAT_MODULE.isEnabled()) return;
    if (!(e.getSender() instanceof ChatPlayer)) return;

    ChatPlayer sender = (ChatPlayer) e.getSender();
    BungeeChatAccount player = AccountManager.getAccount(sender.getUniqueId()).get();
    ChannelType channel = player.getChannelType();

    if (((channel == ChannelType.GLOBAL)
            && (!ModuleManager.isModuleActive(BungeeChatModuleManager.GLOBAL_CHAT_MODULE)
                || !PermissionManager.hasPermission(sender, Permission.COMMAND_GLOBAL)))
        || ((channel == ChannelType.LOCAL)
            && (!ModuleManager.isModuleActive(BungeeChatModuleManager.LOCAL_CHAT_MODULE)
                || !PermissionManager.hasPermission(sender, Permission.COMMAND_LOCAL)))
        || ((channel == ChannelType.STAFF)
            && (!ModuleManager.isModuleActive(BungeeChatModuleManager.STAFF_CHAT_MODULE)
                || !PermissionManager.hasPermission(sender, Permission.COMMAND_STAFFCHAT)))) {
      e.setCancelled(true);

      ChannelType defaultChannel = player.getDefaultChannelType();

      if (((defaultChannel == ChannelType.GLOBAL)
              && PermissionManager.hasPermissionNoMessage(sender, Permission.COMMAND_GLOBAL))
          || ((defaultChannel == ChannelType.LOCAL)
              && PermissionManager.hasPermissionNoMessage(sender, Permission.COMMAND_LOCAL))) {
        player.setChannelType(defaultChannel);
        MessagesService.sendMessage(sender, Messages.BACK_TO_DEFAULT.get());
      }
    }
  }
}
