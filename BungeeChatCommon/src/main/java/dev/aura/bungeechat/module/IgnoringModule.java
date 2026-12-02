package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.IgnoreCommand;
import dev.aura.bungeechat.platform.Platform;

public class IgnoringModule extends Module {
  private IgnoreCommand ignoreCommand;

  @Override
  public String getName() {
    return "Ignoring";
  }

  @Override
  public void onEnable() {
    ignoreCommand = new IgnoreCommand(this);

    Platform.get().registerCommand(ignoreCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(ignoreCommand);
  }
}
