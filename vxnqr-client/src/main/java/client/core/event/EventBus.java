package client.core.event;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Minimal annotation-driven event bus. Dispatch is by exact event class.
 * Listeners may register/unregister while an event is being posted (copy-on-write lists).
 */
public final class EventBus {

    private static final class Listener {
        final Object owner;
        final Method method;
        boolean reportedFailure;

        Listener(Object owner, Method method) {
            this.owner = owner;
            this.method = method;
        }
    }

    private final Map<Class<?>, List<Listener>> listeners = new ConcurrentHashMap<>();

    public void register(Object owner) {
        Set<String> seenSignatures = new HashSet<>();
        for (Class<?> type = owner.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(Subscribe.class)) {
                    continue;
                }
                Class<?>[] params = method.getParameterTypes();
                if (params.length != 1 || !Event.class.isAssignableFrom(params[0])) {
                    throw new IllegalArgumentException("@Subscribe method must take exactly one Event: " + method);
                }
                // An override in a subclass shadows the superclass method; register it only once.
                if (!seenSignatures.add(method.getName() + "#" + params[0].getName())) {
                    continue;
                }
                method.setAccessible(true);
                List<Listener> list = listeners.computeIfAbsent(params[0], k -> new CopyOnWriteArrayList<>());
                boolean duplicate = false;
                for (Listener existing : list) {
                    if (existing.owner == owner && existing.method.equals(method)) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    list.add(new Listener(owner, method));
                }
            }
        }
    }

    public void unregister(Object owner) {
        for (List<Listener> list : listeners.values()) {
            list.removeIf(listener -> listener.owner == owner);
        }
    }

    public <E extends Event> E post(E event) {
        List<Listener> list = listeners.get(event.getClass());
        if (list == null) {
            return event;
        }
        for (Listener listener : list) {
            try {
                listener.method.invoke(listener.owner, event);
            } catch (InvocationTargetException e) {
                // One broken listener must not take down the render/tick loop; report once.
                if (!listener.reportedFailure) {
                    listener.reportedFailure = true;
                    System.err.println("[EventBus] listener failed: " + listener.method);
                    e.getCause().printStackTrace();
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return event;
    }
}
