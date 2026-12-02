package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.HelpOpCommand;
import dev.aura.bungeechat.platform.Platform;

public class HelpOpModule extends Module {
  private HelpOpCommand helpOpCommand;

  @Override
  public String getName() {
    return "HelpOp";
  }

  @Override
  public void onEnable() {
    helpOpCommand = new HelpOpCommand(this);

    Platform.get().registerCommand(helpOpCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(helpOpCommand);
  }
}
