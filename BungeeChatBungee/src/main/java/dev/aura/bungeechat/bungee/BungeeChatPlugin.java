package dev.aura.bungeechat.bungee;

import dev.aura.bungeechat.BungeeChat;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.plugin.PluginManager;

/** BungeeCord entry point: connects BungeeCord to the platform-independent {@link BungeeChat}. */
public class BungeeChatPlugin extends Plugin {
  @Getter private BungeePlatform platform;
  @Getter private BungeeChat bungeeChat;

  @Override
  public void onLoad() {
    platform = new BungeePlatform(this);
    bungeeChat = new BungeeChat(platform);

    bungeeChat.onLoad();
  }

  @Override
  public void onEnable() {
    final PluginManager pluginManager = getProxy().getPluginManager();

    pluginManager.registerListener(this, new BungeeEventForwarder());
    pluginManager.registerListener(this, platform.getTabCompleteListener());

    bungeeChat.onEnable();
  }

  @Override
  public void onDisable() {
    bungeeChat.onDisable();

    getProxy().getPluginManager().unregisterListeners(this);
  }
}
