package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.AlertCommand;
import dev.aura.bungeechat.platform.Platform;

public class AlertModule extends Module {
  private AlertCommand alertCommand;

  @Override
  public String getName() {
    return "Alert";
  }

  @Override
  public void onEnable() {
    alertCommand = new AlertCommand(this);

    Platform.get().registerCommand(alertCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(alertCommand);
  }
}
