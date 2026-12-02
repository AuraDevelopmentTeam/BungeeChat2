package dev.aura.bungeechat.command;

import dev.aura.bungeechat.account.BungeeChatAccountManager;
import dev.aura.bungeechat.api.account.BungeeChatAccount;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.module.SpyModule;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.ChatSender;

public class LocalSpyCommand extends BaseCommand {
  public LocalSpyCommand(SpyModule socialSpyModule) {
    super(
        "localspy",
        Permission.COMMAND_LOCALSPY,
        socialSpyModule.getModuleSection().getStringList("aliases.localspy"));
  }

  @Override
  public void execute(ChatSender sender, String[] args) {
    if (PermissionManager.hasPermission(sender, Permission.COMMAND_LOCALSPY)) {
      if (!(sender instanceof ChatPlayer)) {
        MessagesService.sendMessage(sender, Messages.NOT_A_PLAYER.get());
      } else {
        BungeeChatAccount player = BungeeChatAccountManager.getAccount(sender).get();
        player.toggleLocalSpy();

        if (player.hasLocalSpyEnabled()) {
          MessagesService.sendMessage(sender, Messages.ENABLE_LOCAL_SPY.get(player));
        } else {
          MessagesService.sendMessage(sender, Messages.DISABLE_LOCAL_SPY.get(player));
        }
      }
    }
  }
}
