package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.LocalChatCommand;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.LocalChatListener;
import dev.aura.bungeechat.platform.Platform;

public class LocalChatModule extends Module {
  private LocalChatCommand localChatCommand;
  private LocalChatListener localChatListener;

  @Override
  public String getName() {
    return "LocalChat";
  }

  @Override
  public void onEnable() {
    localChatCommand = new LocalChatCommand(this);
    localChatListener = new LocalChatListener();

    Platform.get().registerCommand(localChatCommand);
    EventBus.register(localChatListener);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(localChatCommand);
    EventBus.unregister(localChatListener);
  }
}
