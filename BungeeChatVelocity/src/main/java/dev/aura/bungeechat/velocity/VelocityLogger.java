package dev.aura.bungeechat.velocity;

import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * {@link java.util.logging.Logger} that writes to the SLF4J logger Velocity gives the plugin,
 * without the color codes.
 *
 * <p>A subclass is needed: Velocity 4 replaces java.util.logging with Log4j, which ignores added
 * handlers.
 */
class VelocityLogger extends Logger {
  private static final Formatter FORMATTER = new SimpleFormatter();

  private final org.slf4j.Logger target;

  VelocityLogger(org.slf4j.Logger target) {
    super(target.getName(), null);

    this.target = target;

    setUseParentHandlers(false);
    // SLF4J decides what is printed
    setLevel(Level.ALL);
  }

  @Override
  public void log(LogRecord record) {
    if (record == null) return;

    final String message = VelocityText.stripColors(FORMATTER.formatMessage(record));
    final Throwable thrown = record.getThrown();
    final int level = record.getLevel().intValue();

    if (level >= Level.SEVERE.intValue()) target.error(message, thrown);
    else if (level >= Level.WARNING.intValue()) target.warn(message, thrown);
    else if (level >= Level.INFO.intValue()) target.info(message, thrown);
    else target.debug(message, thrown);
  }
}
