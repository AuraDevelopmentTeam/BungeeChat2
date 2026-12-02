package dev.aura.bungeechat.module;

import com.typesafe.config.Config;
import dev.aura.bungeechat.message.MessagesService;
import dev.aura.bungeechat.platform.Platform;
import dev.aura.bungeechat.platform.ScheduledTask;
import dev.aura.bungeechat.task.AutomaticBroadcastTask;
import java.util.concurrent.TimeUnit;

public class AutoBroadcastModule extends Module {
  private static final TimeUnit TIME_UNIT = TimeUnit.SECONDS;

  private ScheduledTask automaticBroadcastTask;

  @Override
  public String getName() {
    return "AutoBroadcast";
  }

  @Override
  public void onEnable() {
    Config section = getModuleSection();

    long interval = section.getDuration("interval", TIME_UNIT);
    long delay = Math.min(10, interval / 2);

    automaticBroadcastTask =
        Platform.get()
            .schedule(
                new AutomaticBroadcastTask(
                    MessagesService.getServerListPredicate(section.getConfig("serverList")),
                    section.getStringList("messages"),
                    section.getBoolean("random")),
                delay,
                interval,
                TIME_UNIT);
  }

  @Override
  public void onDisable() {
    automaticBroadcastTask.cancel();
  }
}
