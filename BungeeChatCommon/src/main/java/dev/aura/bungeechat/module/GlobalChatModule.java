package dev.aura.bungeechat.module;

import dev.aura.bungeechat.account.Account;
import dev.aura.bungeechat.api.enums.ChannelType;
import dev.aura.bungeechat.command.GlobalChatCommand;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.GlobalChatListener;
import dev.aura.bungeechat.platform.Platform;

public class GlobalChatModule extends Module {
  private GlobalChatCommand globalChatCommand;
  private GlobalChatListener globalChatListener;

  @Override
  public String getName() {
    return "GlobalChat";
  }

  @Override
  public void onEnable() {
    globalChatCommand = new GlobalChatCommand(this);
    globalChatListener = new GlobalChatListener();

    Platform.get().registerCommand(globalChatCommand);
    EventBus.register(globalChatListener);

    if (getModuleSection().getBoolean("default")
        || !BungeeChatModuleManager.LOCAL_CHAT_MODULE.isEnabled()) {
      Account.staticSetDefaultChannelType(ChannelType.GLOBAL);
    }
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(globalChatCommand);
    EventBus.unregister(globalChatListener);

    Account.staticSetDefaultChannelType(ChannelType.LOCAL);
  }
}
