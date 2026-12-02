package dev.aura.bungeechat.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public method of a {@link Listener} as an event handler. The method must take exactly one
 * parameter: the event.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface EventHandler {
  EventPriority priority() default EventPriority.NORMAL;
}
