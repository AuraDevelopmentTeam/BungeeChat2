package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.LocalSpyCommand;
import dev.aura.bungeechat.command.SocialSpyCommand;
import dev.aura.bungeechat.platform.Platform;

public class SpyModule extends Module {
  private SocialSpyCommand socialSpyCommand;
  private LocalSpyCommand localSpyCommand;

  @Override
  public String getName() {
    return "Spy";
  }

  @Override
  public void onEnable() {
    socialSpyCommand = new SocialSpyCommand(this);
    localSpyCommand = new LocalSpyCommand(this);

    Platform.get().registerCommand(socialSpyCommand);
    Platform.get().registerCommand(localSpyCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(socialSpyCommand);
    Platform.get().unregisterCommand(localSpyCommand);
  }
}
