package dev.aura.bungeechat.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.aura.bungeechat.BungeeChat;
import dev.aura.bungeechat.api.BungeeChatApi;
import java.nio.file.Path;
import lombok.Getter;
import org.slf4j.Logger;

/** Velocity entry point: connects Velocity to the platform-independent {@link BungeeChat}. */
@Plugin(
    id = BungeeChatApi.ID,
    name = "BungeeChat",
    version = BungeeChatApi.VERSION_STR,
    description = BungeeChatApi.DESCRIPTION,
    url = BungeeChatApi.URL,
    authors = {BungeeChatApi.AUTHOR_BRAINSTONE, BungeeChatApi.AUTHOR_SHAWN},
    // Optional: only loaded first when present (prefixes and suffixes, signed chat)
    dependencies = {
      @Dependency(id = "luckperms", optional = true),
      @Dependency(id = "signedvelocity", optional = true)
    })
public final class BungeeChatVelocity {
  private final ProxyServer proxy;
  @Getter private final VelocityPlatform platform;
  @Getter private final BungeeChat bungeeChat;

  @Inject
  public BungeeChatVelocity(ProxyServer proxy, Logger logger, @DataDirectory Path dataDirectory) {
    this.proxy = proxy;
    this.platform = new VelocityPlatform(this, proxy, dataDirectory, logger);
    this.bungeeChat = new BungeeChat(platform);
  }

  @Subscribe
  public void onProxyInitialization(ProxyInitializeEvent event) {
    bungeeChat.onLoad();

    new VelocityEventForwarder(platform).register(this, proxy.getEventManager());

    bungeeChat.onEnable();
  }

  @Subscribe
  public void onProxyShutdown(ProxyShutdownEvent event) {
    bungeeChat.onDisable();
  }
}
