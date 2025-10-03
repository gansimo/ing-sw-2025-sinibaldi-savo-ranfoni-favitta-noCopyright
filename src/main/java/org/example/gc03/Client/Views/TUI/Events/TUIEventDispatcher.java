package org.example.gc03.Client.Views.TUI.Events;

import org.example.gc03.Client.Views.TUI.ViewTUI;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * The {@code TUIEventDispatcher} is a central hub for managing and distributing events
 * within the Text User Interface (TUI) components. It implements a publish-subscribe
 * pattern, allowing various parts of the TUI to communicate asynchronously and
 * in a decoupled manner.
 * <p>
 * It ensures that event handling occurs safely on the TUI's dedicated thread
 * by queuing event processing via {@link ViewTUI#runLater(Runnable)}.
 * </p>
 */
public class TUIEventDispatcher {
    private final Map<Class<? extends TUIEvent>, List<Consumer<TUIEvent>>> subscribers = new HashMap<>();

    /**
     * Subscribes a handler to a specific type of TUI event.
     * When an event of the specified type is published, the provided handler will be executed.
     * Multiple handlers can subscribe to the same event type.
     *
     * @param eventType The class of the event to subscribe to (e.g., {@code MyCustomEvent.class}).
     * @param handler The {@link Consumer} function that will process the event.
     * @param <T> The specific type of {@link TUIEvent} being subscribed.
     */
    public <T extends TUIEvent> void subscribe(Class<T> eventType, Consumer<T> handler) {
        subscribers.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>())
                .add((Consumer<TUIEvent>) handler);
    }

    /**
     * Unsubscribes a previously registered handler from a specific event type.
     * For successful unsubscription, the {@code handler} instance passed must be
     * the exact same instance that was used during subscription.
     *
     * @param eventType The class of the event to unsubscribe from.
     * @param handler The {@link Consumer} instance to remove.
     * @param <T> The specific type of {@link TUIEvent} being unsubscribed.
     */
    public <T extends TUIEvent> void unsubscribe(Class<T> eventType, Consumer<T> handler) {
        List<Consumer<TUIEvent>> handlers = subscribers.get(eventType);
        if (handlers != null) {
            handlers.remove(handler);
        }
    }

    /**
     * Publishes a {@link TUIEvent} to all registered subscribers of that event type.
     * The processing of the event (i.e., the execution of subscriber handlers) is
     * automatically queued to run on the TUI's main thread via {@link ViewTUI#runLater(Runnable)},
     * ensuring thread safety for UI updates.
     *
     * @param event The {@link TUIEvent} instance to publish.
     */
    public void publish(TUIEvent event) {
        ViewTUI.runLater(() -> {
            List<Consumer<TUIEvent>> handlers = subscribers.get(event.getClass());
            if (handlers != null) {
                for (Consumer<TUIEvent> handler : handlers) {
                    handler.accept(event);
                }
            }
        });
    }
}