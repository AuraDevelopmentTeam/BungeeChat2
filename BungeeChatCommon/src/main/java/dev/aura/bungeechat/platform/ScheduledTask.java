package dev.aura.bungeechat.platform;

/** Handle of a task scheduled through the {@link ChatPlatform}. */
public interface ScheduledTask {
  void cancel();
}
