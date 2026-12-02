package dev.aura.bungeechat.event;

/** Order in which event handlers run: {@link #LOWEST} first, {@link #HIGHEST} last. */
public enum EventPriority {
  LOWEST,
  LOW,
  NORMAL,
  HIGH,
  HIGHEST
}
