package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.LocalToCommand;
import dev.aura.bungeechat.platform.Platform;

public class LocalToModule extends Module {

  private LocalToCommand localToCommand;

  @Override
  public String getName() {
    return "LocalTo";
  }

  @Override
  public void onEnable() {
    localToCommand = new LocalToCommand(this);

    Platform.get().registerCommand(localToCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(localToCommand);
  }
}
