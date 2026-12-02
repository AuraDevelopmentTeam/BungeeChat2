package dev.aura.bungeechat.module;

import dev.aura.bungeechat.command.MessageCommand;
import dev.aura.bungeechat.command.MessageToggleCommand;
import dev.aura.bungeechat.command.ReplyCommand;
import dev.aura.bungeechat.platform.Platform;

public class MessengerModule extends Module {
  private MessageCommand messageCommand;
  private ReplyCommand replyCommand;
  private MessageToggleCommand toggleCommand;

  @Override
  public String getName() {
    return "Messenger";
  }

  @Override
  public void onEnable() {
    messageCommand = new MessageCommand(this);
    replyCommand = new ReplyCommand(this);
    toggleCommand = new MessageToggleCommand(this);

    Platform.get().registerCommand(messageCommand);
    Platform.get().registerCommand(replyCommand);
    Platform.get().registerCommand(toggleCommand);
  }

  @Override
  public void onDisable() {
    Platform.get().unregisterCommand(messageCommand);
    Platform.get().unregisterCommand(replyCommand);
    Platform.get().unregisterCommand(toggleCommand);
  }
}
