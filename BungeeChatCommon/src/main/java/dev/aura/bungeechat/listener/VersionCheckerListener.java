package dev.aura.bungeechat.listener;

import dev.aura.bungeechat.BungeeChat;
import dev.aura.bungeechat.event.EventHandler;
import dev.aura.bungeechat.event.EventPriority;
import dev.aura.bungeechat.event.Listener;
import dev.aura.bungeechat.event.PostLoginEvent;
import dev.aura.bungeechat.message.Messages;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.permission.Permission;
import dev.aura.bungeechat.permission.PermissionManager;
import dev.aura.bungeechat.platform.ChatPlayer;
import dev.aura.bungeechat.platform.Platform;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class VersionCheckerListener implements Listener {
  private static final long FIVE_MINUTES = TimeUnit.MINUTES.toMillis(5);

  private long lastCheck = System.currentTimeMillis();
  private final boolean checkOnAdminLogin;

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onPlayerJoin(PostLoginEvent e) {
    ChatPlayer player = e.getPlayer();

    if (PermissionManager.hasPermission(player, Permission.CHECK_VERSION)) {
      BungeeChat instance = BungeeChat.getInstance();

      Platform.get().schedule(new VersionCheckerTask(player, instance), 1, TimeUnit.SECONDS);
    }
  }

  @RequiredArgsConstructor
  private class VersionCheckerTask implements Runnable {
    private final ChatPlayer player;
    private final BungeeChat instance;

    @Override
    public void run() {
      if (checkOnAdminLogin || ((lastCheck + FIVE_MINUTES) < System.currentTimeMillis())) {
        instance.getLatestVersion(true);
        lastCheck = System.currentTimeMillis();
      }

      if (!instance.isLatestVersion() && player.isConnected()) {
        MessagesService.sendMessage(
            player, Messages.UPDATE_AVAILABLE.get(player, instance.getLatestVersion()));
      }
    }
  }
}
