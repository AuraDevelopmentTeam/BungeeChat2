package dev.aura.bungeechat.module;

import dev.aura.bungeechat.config.Configuration;
import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.VersionCheckerListener;

public class VersionCheckerModule extends Module {
  private VersionCheckerListener versionCheckerListener;

  @Override
  public String getName() {
    return "VersionChecker";
  }

  @Override
  public boolean isEnabled() {
    return super.isEnabled() && Configuration.get().getBoolean("Miscellaneous.checkForUpdates");
  }

  @Override
  public void onEnable() {
    versionCheckerListener =
        new VersionCheckerListener(getModuleSection().getBoolean("checkOnAdminLogin"));

    EventBus.register(versionCheckerListener);
  }

  @Override
  public void onDisable() {
    EventBus.unregister(versionCheckerListener);
  }
}
