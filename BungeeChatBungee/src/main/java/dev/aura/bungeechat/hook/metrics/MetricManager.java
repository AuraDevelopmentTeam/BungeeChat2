package dev.aura.bungeechat.hook.metrics;

import lombok.experimental.UtilityClass;
import net.md_5.bungee.api.plugin.Plugin;
import org.bstats.bungeecord.Metrics;

@UtilityClass
public class MetricManager {
  public static void sendMetrics(Plugin plugin) {
    Metrics metrics = new Metrics(plugin, 927);

    metrics.addCustomChart(new ModuleData());
    metrics.addCustomChart(new LanguageData());
  }
}
