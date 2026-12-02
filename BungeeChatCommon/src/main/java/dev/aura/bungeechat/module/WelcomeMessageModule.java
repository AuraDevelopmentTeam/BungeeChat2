package dev.aura.bungeechat.module;

import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.WelcomeMessageListener;

public class WelcomeMessageModule extends Module {
  private WelcomeMessageListener welcomeMessageListener;

  @Override
  public String getName() {
    return "WelcomeMessage";
  }

  @Override
  public void onEnable() {
    welcomeMessageListener = new WelcomeMessageListener();

    EventBus.register(welcomeMessageListener);
  }

  @Override
  public void onDisable() {
    EventBus.unregister(welcomeMessageListener);
  }
}
