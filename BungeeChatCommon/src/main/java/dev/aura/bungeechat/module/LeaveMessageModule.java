package dev.aura.bungeechat.module;

import dev.aura.bungeechat.event.EventBus;
import dev.aura.bungeechat.listener.LeaveMessageListener;

public class LeaveMessageModule extends Module {
  private LeaveMessageListener leaveMessageListener;

  @Override
  public String getName() {
    return "LeaveMessage";
  }

  @Override
  public void onEnable() {
    leaveMessageListener = new LeaveMessageListener();

    EventBus.register(leaveMessageListener);
  }

  @Override
  public void onDisable() {
    EventBus.unregister(leaveMessageListener);
  }
}
