package dev.aura.bungeechat.bungee;

import dev.aura.bungeechat.command.BaseCommand;
import lombok.Getter;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;

/**
 * Registers a {@link BaseCommand} on BungeeCord. BungeeCord checks the permission before calling
 * {@link #execute(CommandSender, String[])}, as it did for the commands before.
 */
public class BungeeCommandAdapter extends Command {
  @Getter private final BaseCommand command;

  public BungeeCommandAdapter(BaseCommand command) {
    super(command.getName(), command.getPermission(), command.getAliases());

    this.command = command;
  }

  @Override
  public void execute(CommandSender sender, String[] args) {
    command.execute(BungeeSenders.wrap(sender), args);
  }
}
