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
import dev.aura.bungeechat.message.Context;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.module.BungeeChatModuleManager;
import dev.aura.bungeechat.platform.ChatPlayer;
import java.util.List;

public class LocalChatListener implements Listener {
  private final boolean passToBackendServer =
      BungeeChatModuleManager.LOCAL_CHAT_MODULE
          .getModuleSection()
          .getBoolean("passToBackendServer");
  private final boolean passTransparently =
      BungeeChatModuleManager.LOCAL_CHAT_MODULE.getModuleSection().getBoolean("passTransparently");
  private final boolean logTransparentLocal =
      BungeeChatModuleManager.LOCAL_CHAT_MODULE
          .getModuleSection()
          .getBoolean("logTransparentLocal");
  private final Config passThruServerListSection =
      BungeeChatModuleManager.LOCAL_CHAT_MODULE.getModuleSection().getConfig("passThruServerList");
  private final boolean passThruServerListEnabled = passThruServerListSection.getBoolean("enabled");
  private final List<String> passThruServers = passThruServerListSection.getStringList("list");
  private final Config globalSymbolSection =
      BungeeChatModuleManager.GLOBAL_CHAT_MODULE.getModuleSection().getConfig("symbol");

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerChat(ChatEvent e) {
    if (e.isCancelled()) return;
    if (!(e.getSender() instanceof ChatPlayer)) return;

    ChatPlayer sender = (ChatPlayer) e.getSender();
    BungeeChatAccount account = BungeeChatAccountManager.getAccount(sender).get();
    String message = e.getMessage();

    if (ChatUtils.isCommand(message)) return;

    if (globalSymbolSection.getBoolean("enabled"))
      if (message.startsWith(globalSymbolSection.getString("symbol"))) return;

    if (account.getChannelType() == ChannelType.LOCAL) {
      if (!MessagesService.getLocalPredicate().test(account)) {
        MessagesService.sendMessage(sender, Messages.NOT_IN_LOCAL_SERVER.get());

        return;
      }

      final boolean passThruServer =
          passTransparently
              || (passThruServerListEnabled && passThruServers.contains(account.getServerName()));

      // Cancel event only if we don't want the backend server to receive it
      e.setCancelled(!(passToBackendServer || passThruServer));
      // Was just cancelled, or we want to process all local chat regardless
      if (e.isCancelled() || (passToBackendServer && !passThruServer)) {
        MessagesService.sendLocalMessage(sender, message);
      }
      // still log and spy after transparently sent messages
      if (passTransparently && logTransparentLocal) {
        MessagesService.sendTransparentMessage(new Context(sender, message));
      }
    }
  }
}
