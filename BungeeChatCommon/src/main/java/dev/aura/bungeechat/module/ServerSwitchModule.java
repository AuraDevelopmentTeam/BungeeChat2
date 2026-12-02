package dev.aura.bungeechat.module;

import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.ServerSwitchListener;

public class ServerSwitchModule extends Module {
  private ServerSwitchListener serverSwitchListener;

  @Override
  public String getName() {
    return "ServerSwitchMessages";
  }

  @Override
  public void onEnable() {
    serverSwitchListener = new ServerSwitchListener();

    EventBus.register(serverSwitchListener);
  }

  @Override
  public void onDisable() {
    EventBus.unregister(serverSwitchListener);
  }
}
