package dev.aura.bungeechat.bungee;

import dev.aura.bungeechat.platform.ChatSender;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;

/** {@link ChatSender} backed by a BungeeCord {@link CommandSender}. */
@RequiredArgsConstructor
class BungeeSender implements ChatSender {
  @Getter private final CommandSender handle;

  @Override
  public String getName() {
    return handle.getName();
  }

  @Override
  public boolean hasPermission(String permission) {
    return handle.hasPermission(permission);
  }

  @Override
  public void sendMessage(String message) {
    handle.sendMessage(TextComponent.fromLegacyText(message));
  }

  @Override
  public String toString() {
    return String.valueOf(getName());
  }
}
