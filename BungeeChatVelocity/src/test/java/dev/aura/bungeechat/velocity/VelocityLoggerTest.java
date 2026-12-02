package dev.aura.bungeechat.velocity;

import java.util.logging.Logger;
import org.junit.Test;
import org.mockito.Mockito;

public class VelocityLoggerTest {
  @Test
  public void logsGoToSlf4jWithoutColors() {
    final org.slf4j.Logger target = Mockito.mock(org.slf4j.Logger.class);
    Mockito.when(target.getName()).thenReturn("bungeechat");
    final Logger logger = new VelocityLogger(target);
    final RuntimeException error = new RuntimeException("boom");

    logger.info("§eVersion: §a1.0");
    logger.warning("§eCareful");
    logger.log(java.util.logging.Level.SEVERE, "Broken", error);
    logger.fine("Details");

    Mockito.verify(target).info("Version: 1.0", (Throwable) null);
    Mockito.verify(target).warn("Careful", (Throwable) null);
    Mockito.verify(target).error("Broken", error);
    Mockito.verify(target).debug("Details", (Throwable) null);
  }
}
