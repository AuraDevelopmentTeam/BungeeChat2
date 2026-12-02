package dev.aura.bungeechat.module;

import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.MOTDListener;

public class MOTDModule extends Module {
  private MOTDListener motdListener;

  @Override
  public String getName() {
    return "MOTD";
  }

  @Override
  public void onEnable() {
    motdListener = new MOTDListener();

    EventBus.register(motdListener);
  }

  @Override
  public void onDisable() {
    EventBus.unregister(motdListener);
  }
}
