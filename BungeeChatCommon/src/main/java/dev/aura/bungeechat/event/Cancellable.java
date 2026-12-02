package dev.aura.bungeechat.event;

public interface Cancellable {
  boolean isCancelled();

  void setCancelled(boolean cancelled);
}
