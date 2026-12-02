package dev.aura.bungeechat.permission;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PermissionManager {
  public static boolean hasPermissionNoMessage(ChatPlayer player, Permission permission) {
    return player.hasPermission(permission.getStringedPermission());
  }

  public static boolean hasPermissionNoMessage(ChatSender sender, Permission permission) {
    return !(sender instanceof ChatPlayer)
        || hasPermissionNoMessage((ChatPlayer) sender, permission);
  }

  public static boolean hasPermissionNoMessage(BungeeChatAccount account, Permission permission) {
    return hasPermissionNoMessage(
        BungeeChatAccountManager.getCommandSender(account).get(), permission);
  }

  public static boolean hasPermission(ChatPlayer player, Permission permission) {
    return hasPermission(player, permission, true);
  }

  public static boolean hasPermission(ChatSender sender, Permission permission) {
    return !(sender instanceof ChatPlayer) || hasPermission((ChatPlayer) sender, permission);
  }

  public static boolean hasPermission(BungeeChatAccount account, Permission permission) {
    return hasPermission(BungeeChatAccountManager.getCommandSender(account).get(), permission);
  }

  public static boolean hasPermission(
      ChatPlayer player, Permission permission, boolean sendMessage) {
    if (hasPermissionNoMessage(player, permission)) return true;
    else {
      if (sendMessage && permission.getWarnOnLackingPermission()) {
        MessagesService.sendMessage(player, Messages.NO_PERMISSION.get(player));
      }

      return false;
    }
  }

  public static boolean hasPermission(
      ChatSender sender, Permission permission, boolean sendMessage) {
    return !(sender instanceof ChatPlayer)
        || hasPermission((ChatPlayer) sender, permission, sendMessage);
  }

  public static boolean hasPermission(
      BungeeChatAccount account, Permission permission, boolean sendMessage) {
    return hasPermission(
        BungeeChatAccountManager.getCommandSender(account).get(), permission, sendMessage);
  }
}
