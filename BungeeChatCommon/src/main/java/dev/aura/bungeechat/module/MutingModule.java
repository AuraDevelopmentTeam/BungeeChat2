package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.MuteCommand;
import dev.aura.bungeechat.command.TempMuteCommand;
import dev.aura.bungeechat.command.UnmuteCommand;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.MutingListener;
import dev.aura.bungeechat.platform.Platform;

public class MutingModule extends Module {
  private MuteCommand muteCommand;
  private TempMuteCommand tempMuteCommand;
  private UnmuteCommand unmuteCommand;
  private MutingListener mutingListener;
  private final String[] mutePlugins = {
    "AdvancedBan", "BungeeBan", "BungeeSystem", "BungeeAdminTools", "Banmanager"
  };

  @Override
  public String getName() {
    return "Muting";
  }

  @Override
  public boolean isEnabled() {
    if (!super.isEnabled()) return false;

    if (getModuleSection().getBoolean("disableWithOtherMutePlugins")) {
      for (String mutePlugin : mutePlugins) {
        if (Platform.get().isPluginLoaded(mutePlugin)) return false;
      }
    }

    return true;
  }

  @Override
  public void onEnable() {
    muteCommand = new MuteCommand(this);
    tempMuteCommand = new TempMuteCommand(this);
    unmuteCommand = new UnmuteCommand(this);
    mutingListener = new MutingListener(this);

    Platform.get().registerCommand(muteCommand);
    Platform.get().registerCommand(tempMuteCommand);
    Platform.get().registerCommand(unmuteCommand);
    EventBus.register(mutingListener);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(muteCommand);
    Platform.get().unregisterCommand(tempMuteCommand);
    Platform.get().unregisterCommand(unmuteCommand);
    EventBus.unregister(mutingListener);
  }
}
