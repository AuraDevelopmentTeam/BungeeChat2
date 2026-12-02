package dev.aura.bungeechat.event;

import dev.aura.bungeechat.util.LoggerHelper;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;

/**
 * Event bus of BungeeChat, independent of the proxy.
 *
 * <p>Listeners register here instead of on the proxy. The platform posts the proxy events it
 * forwards (chat, login, server switch, disconnect) once per priority with {@link #post(Object,
 * EventPriority)}, so BungeeChat handlers keep their place among the other plugins' handlers.
 * Internal events are posted with {@link #post(Object)}.
 */
@UtilityClass
public class EventBus {
  private static final List<Handler> handlers = new CopyOnWriteArrayList<>();

  public static void register(Listener listener) {
    for (Method method : listener.getClass().getMethods()) {
      final EventHandler annotation = method.getAnnotation(EventHandler.class);

      if ((annotation == null) || (method.getParameterCount() != 1)) continue;

      handlers.add(
          new Handler(listener, method, method.getParameterTypes()[0], annotation.priority()));
    }
  }

  public static void unregister(Listener listener) {
    if (listener == null) return;

    handlers.removeIf(handler -> handler.listener == listener);
  }

  public static void unregisterAll() {
    handlers.clear();
  }

  /** Posts an event to every handler, from {@link EventPriority#LOWEST} to HIGHEST. */
  public static <E> E post(E event) {
    for (EventPriority priority : EventPriority.values()) {
      post(event, priority);
    }

    return event;
  }

  /** Posts an event to the handlers of one priority only. */
  public static <E> E post(E event, EventPriority priority) {
    for (Handler handler : handlers) {
      if ((handler.priority == priority) && handler.eventType.isInstance(event)) {
        handler.invoke(event);
      }
    }

    return event;
  }

  /** Checks if any handler listens to this event type at this priority. */
  public static boolean hasHandlers(Class<?> eventType, EventPriority priority) {
    return handlers.stream()
        .anyMatch(handler ->
            (handler.priority == priority) && handler.eventType.isAssignableFrom(eventType));
  }

  @RequiredArgsConstructor
  private static class Handler {
    private final Listener listener;
    private final Method method;
    private final Class<?> eventType;
    private final EventPriority priority;

    void invoke(Object event) {
      try {
        method.invoke(listener, event);
      } catch (InvocationTargetException e) {
        LoggerHelper.warning(
            "Error dispatching event " + event + " to listener " + listener, e.getCause());
      } catch (IllegalAccessException e) {
        LoggerHelper.warning("Cannot access event handler " + method, e);
      }
    }
  }
}
