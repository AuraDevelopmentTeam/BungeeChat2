package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.StaffChatCommand;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.StaffChatListener;
import dev.aura.bungeechat.platform.Platform;

public class StaffChatModule extends Module {
  private StaffChatCommand staffChatCommand;
  private StaffChatListener staffChatListener;

  @Override
  public String getName() {
    return "StaffChat";
  }

  @Override
  public void onEnable() {
    staffChatCommand = new StaffChatCommand(this);
    staffChatListener = new StaffChatListener();

    Platform.get().registerCommand(staffChatCommand);
    EventBus.register(staffChatListener);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(staffChatCommand);
    EventBus.unregister(staffChatListener);
  }
}
