package dev.aura.bungeechat.module;

import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.JoinMessageListener;

public class JoinMessageModule extends Module {
  private JoinMessageListener joinMessageListener;

  @Override
  public String getName() {
    return "JoinMessage";
  }

  @Override
  public void onEnable() {
    joinMessageListener = new JoinMessageListener();

    EventBus.register(joinMessageListener);
  }

  @Override
  public void onDisable() {
    EventBus.unregister(joinMessageListener);
  }
}
