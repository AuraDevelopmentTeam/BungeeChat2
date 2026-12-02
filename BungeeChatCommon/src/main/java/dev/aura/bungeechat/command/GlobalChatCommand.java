package dev.aura.bungeechat.command;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.api.enums.AccountType;
import dev.aura.bungeechat.api.enums.ChannelType;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.module.GlobalChatModule;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;
import dev.aura.bungeechat.platform.Platform;

public class GlobalChatCommand extends BaseCommand {
  public GlobalChatCommand(GlobalChatModule globalChatModule) {
    super(
        "global",
        Permission.COMMAND_GLOBAL,
        globalChatModule.getModuleSection().getStringList("aliases"));
  }

  @Override
  public void execute(ChatSender sender, String[] args) {
    if (!PermissionManager.hasPermission(sender, Permission.COMMAND_GLOBAL)) return;

    BungeeChatAccount account = BungeeChatAccountManager.getAccount(sender).get();

    if (!MessagesService.getGlobalPredicate().test(account)
        && (account.getAccountType() == AccountType.PLAYER)) {
      MessagesService.sendMessage(sender, Messages.NOT_IN_GLOBAL_SERVER.get());

      return;
    }

    if (args.length < 1) {
      if (!(sender instanceof ChatPlayer)) {
        MessagesService.sendMessage(sender, Messages.NOT_A_PLAYER.get());
        return;
      }

      // Without chat interception the channel would be ignored: only /global <message> works
      if (!Platform.get().canInterceptChat((ChatPlayer) sender)) {
        MessagesService.sendMessage(
            sender, Messages.INCORRECT_USAGE.get(sender, "/global <message>"));
      } else if (PermissionManager.hasPermission(sender, Permission.COMMAND_GLOBAL_TOGGLE)) {
        BungeeChatAccount player = BungeeChatAccountManager.getAccount(sender).get();

        if (player.getChannelType() == ChannelType.GLOBAL) {
          ChannelType defaultChannelType = player.getDefaultChannelType();
          player.setChannelType(defaultChannelType);

          if (defaultChannelType == ChannelType.LOCAL) {
            MessagesService.sendMessage(sender, Messages.ENABLE_LOCAL.get());
          } else {
            MessagesService.sendMessage(sender, Messages.GLOBAL_IS_DEFAULT.get());
          }
        } else {
          player.setChannelType(ChannelType.GLOBAL);
          MessagesService.sendMessage(sender, Messages.ENABLE_GLOBAL.get());
        }
      } else {
        MessagesService.sendMessage(
            sender, Messages.INCORRECT_USAGE.get(sender, "/global <message>"));
      }
    } else {
      String finalMessage = String.join(" ", args);

      MessagesService.sendGlobalMessage(sender, finalMessage);
    }
  }
}
