package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.ClearChatCommand;
import dev.aura.bungeechat.platform.Platform;

public class ClearChatModule extends Module {
  private ClearChatCommand clearChatCommand;

  @Override
  public String getName() {
    return "ClearChat";
  }

  @Override
  public void onEnable() {
    clearChatCommand = new ClearChatCommand(this);

    Platform.get().registerCommand(clearChatCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(clearChatCommand);
  }
}
