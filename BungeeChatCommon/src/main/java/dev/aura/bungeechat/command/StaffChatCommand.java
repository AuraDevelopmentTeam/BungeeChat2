package dev.aura.bungeechat.command;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.api.enums.ChannelType;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.module.StaffChatModule;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.Platform;

public class StaffChatCommand extends BaseCommand {
  public StaffChatCommand(StaffChatModule staffChatModule) {
    super(
        "staffchat",
        Permission.COMMAND_STAFFCHAT,
        staffChatModule.getModuleSection().getStringList("aliases"));
  }

  @Override
  public void execute(ChatSender sender, String[] args) {
    if (!PermissionManager.hasPermission(sender, Permission.COMMAND_STAFFCHAT)) return;

    if ((args.length == 0)
        && (sender instanceof ChatPlayer)
        && !Platform.get().canInterceptChat((ChatPlayer) sender)) {
      // Without chat interception the channel would be ignored: only /staffchat <message> works
      MessagesService.sendMessage(
          sender, Messages.INCORRECT_USAGE.get(sender, "/staffchat <message>"));
    } else if (args.length == 0) {
      BungeeChatAccount player = BungeeChatAccountManager.getAccount(sender).get();

      if (player.getChannelType() == ChannelType.STAFF) {
        ChannelType defaultChannelType = player.getDefaultChannelType();
        player.setChannelType(defaultChannelType);

        if (defaultChannelType == ChannelType.LOCAL) {
          MessagesService.sendMessage(sender, Messages.ENABLE_LOCAL.get());
        } else {
          MessagesService.sendMessage(sender, Messages.ENABLE_GLOBAL.get());
        }
      } else {
        player.setChannelType(ChannelType.STAFF);
        MessagesService.sendMessage(sender, Messages.ENABLE_STAFFCHAT.get());
      }
    } else {
      String finalMessage = String.join(" ", args);

      MessagesService.sendStaffMessage(sender, finalMessage);
    }
  }
}
