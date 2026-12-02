package dev.aura.bungeechat.velocity;

import com.velocitypowered.api.command.CommandSource;
import dev.aura.bungeechat.platform.ChatSender;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** {@link ChatSender} backed by a Velocity {@link CommandSource} (the console here). */
@RequiredArgsConstructor
class VelocitySender implements ChatSender {
  @Getter private final CommandSource handle;

  @Override
  public String getName() {
    return "CONSOLE";
  }

  @Override
  public boolean hasPermission(String permission) {
    return handle.hasPermission(permission);
  }

  @Override
  public void sendMessage(String message) {
    handle.sendMessage(VelocityText.fromLegacy(message));
  }

  @Override
  public String toString() {
    return getName();
  }
}
