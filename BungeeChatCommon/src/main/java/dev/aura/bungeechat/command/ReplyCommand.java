package dev.aura.bungeechat.command;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.module.MessengerModule;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatSender;
import java.util.HashMap;
import java.util.Optional;

public class ReplyCommand extends BaseCommand {
  private static HashMap<ChatSender, ChatSender> replies;

  public ReplyCommand(MessengerModule messengerModule) {
    super(
        "reply",
        Permission.COMMAND_MESSAGE,
        messengerModule.getModuleSection().getStringList("aliases.reply"));

    if (replies == null) {
      replies = new HashMap<>();
    } else {
      replies.clear();
    }
  }

  protected static void setReply(ChatSender sender, ChatSender target) {
    replies.put(sender, target);
    replies.put(target, sender);
  }

  private static ChatSender getReplier(ChatSender player) {
    return replies.get(player);
  }

  @Override
  public void execute(ChatSender sender, String[] args) {
    if (!PermissionManager.hasPermission(sender, Permission.COMMAND_MESSAGE)) return;

    if (args.length < 1) {
      MessagesService.sendMessage(sender, Messages.INCORRECT_USAGE.get(sender, "/reply <message>"));
      return;
    }

    ChatSender initialTarget = getReplier(sender);
    Optional<BungeeChatAccount> targetAccount = BungeeChatAccountManager.getAccount(initialTarget);

    if ((initialTarget != null) && !targetAccount.isPresent()) {
      MessagesService.sendMessage(sender, Messages.REPLY_OFFLINE.get());
      return;
    } else if (!targetAccount.isPresent()
        || (targetAccount.get().isVanished()
            && !PermissionManager.hasPermission(sender, Permission.COMMAND_VANISH_VIEW))) {
      MessagesService.sendMessage(sender, Messages.NO_REPLY.get());
      return;
    }

    ChatSender target = BungeeChatAccountManager.getCommandSender(targetAccount.get()).get();

    if (!targetAccount.get().hasMessengerEnabled()
        && !PermissionManager.hasPermission(sender, Permission.BYPASS_TOGGLE_MESSAGE)) {
      MessagesService.sendMessage(sender, Messages.HAS_MESSENGER_DISABLED.get(target));
      return;
    }

    String finalMessage = String.join(" ", args);

    MessagesService.sendPrivateMessage(sender, target, finalMessage);
    ReplyCommand.setReply(sender, target);
  }
}
