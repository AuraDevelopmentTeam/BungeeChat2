package dev.aura.bungeechat.velocity;

import com.velocitypowered.api.command.SimpleCommand;
import dev.aura.bungeechat.command.BaseCommand;
import dev.aura.bungeechat.util.LoggerHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Registers a {@link BaseCommand} on Velocity. */
@RequiredArgsConstructor
public class VelocityCommandAdapter implements SimpleCommand {
  private static final String[] EMPTY_ARGUMENT = {""};

  @Getter private final BaseCommand command;

  @Override
  public void execute(Invocation invocation) {
    command.execute(VelocitySenders.wrap(invocation.source()), invocation.arguments());
  }

  @Override
  public List<String> suggest(Invocation invocation) {
    // Velocity gives no argument for "/command ", BungeeCord gave one empty argument.
    // The commands were written for BungeeCord.
    final String[] args =
        (invocation.arguments().length == 0) ? EMPTY_ARGUMENT : invocation.arguments();
    Collection<String> suggestions = null;

    try {
      suggestions = command.tabComplete(VelocitySenders.wrap(invocation.source()), args);
    } catch (RuntimeException e) {
      LoggerHelper.warning("Uncaught error during tabcomplete of /" + command.getName(), e);
    }

    return (suggestions == null) ? Collections.emptyList() : new ArrayList<>(suggestions);
  }

  @Override
  public boolean hasPermission(Invocation invocation) {
    return command.hasPermission(VelocitySenders.wrap(invocation.source()));
  }
}
