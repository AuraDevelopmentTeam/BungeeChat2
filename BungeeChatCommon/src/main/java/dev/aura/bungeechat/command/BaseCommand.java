package dev.aura.bungeechat.command;

import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.platform.ChatSender;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import lombok.Getter;

/**
 * A BungeeChat command, independent of the proxy.
 *
 * <p>The platform registers it on the proxy (aliases and permission included) and calls {@link
 * #execute(ChatSender, String[])} and {@link #tabComplete(ChatSender, String[])}.
 */
@Getter
public abstract class BaseCommand {
  private final String name;
  private final String permission;
  private final String[] aliases;

  protected static String[] stringListToArray(List<String> list) {
    return list.toArray(new String[0]);
  }

  public BaseCommand(String name) {
    this(name, "");
  }

  public BaseCommand(String name, Permission permission) {
    this(name, permission, new String[0]);
  }

  public BaseCommand(String name, String permission) {
    this(name, permission, new String[0]);
  }

  public BaseCommand(String name, List<String> aliases) {
    this(name, "", aliases);
  }

  public BaseCommand(String name, String[] aliases) {
    this(name, "", aliases);
  }

  public BaseCommand(String name, Permission permission, List<String> aliases) {
    this(name, permission, stringListToArray(aliases));
  }

  public BaseCommand(String name, String permission, List<String> aliases) {
    this(name, permission, stringListToArray(aliases));
  }

  public BaseCommand(String name, Permission permission, String[] aliases) {
    this(name, permission.getStringedPermission(), aliases);
  }

  public BaseCommand(String name, String permission, String[] aliases) {
    this.name = name;
    this.permission = permission;
    this.aliases = aliases;
  }

  public abstract void execute(ChatSender sender, String[] args);

  public Collection<String> tabComplete(ChatSender sender, String[] args) {
    return Collections.emptyList();
  }

  /** Same rule as the proxies: no permission set means everybody may use the command. */
  public boolean hasPermission(ChatSender sender) {
    return (permission == null) || permission.isEmpty() || sender.hasPermission(permission);
  }
}
