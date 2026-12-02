package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.VanishCommand;
import dev.aura.bungeechat.platform.Platform;

public class VanishModule extends Module {
  private VanishCommand vanishCommand;

  @Override
  public String getName() {
    return "Vanish";
  }

  @Override
  public void onEnable() {
    vanishCommand = new VanishCommand(this);

    Platform.get().registerCommand(vanishCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(vanishCommand);
  }
}
