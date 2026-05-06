package com.cli.core.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventBusTest {

    private EventBus bus;

    @BeforeEach
    void setUp() {
        bus = EventBus.getInstance();
        bus.clear();
    }

    @Test
    void publishAndSubscribe() {
        List<String> received = new ArrayList<>();
        bus.subscribe(ThemeChangedEvent.class, e -> received.add(e.themeName()));

        bus.publish(new ThemeChangedEvent("Dracula"));

        assertEquals(1, received.size());
        assertEquals("Dracula", received.get(0));
    }

    @Test
    void multipleSubscribers() {
        List<Integer> counts = new ArrayList<>();
        bus.subscribe(ThemeChangedEvent.class, e -> counts.add(1));
        bus.subscribe(ThemeChangedEvent.class, e -> counts.add(2));

        bus.publish(new ThemeChangedEvent("Dark"));

        assertEquals(2, counts.size());
    }

    @Test
    void subscriberExceptionDoesNotAffectOthers() {
        List<String> received = new ArrayList<>();
        bus.subscribe(ThemeChangedEvent.class, e -> { throw new RuntimeException("boom"); });
        bus.subscribe(ThemeChangedEvent.class, e -> received.add("ok"));

        bus.publish(new ThemeChangedEvent("Test"));

        assertEquals(1, received.size());
        assertEquals("ok", received.get(0));
    }

    @Test
    void unsubscribe() {
        List<String> received = new ArrayList<>();
        var handler = (java.util.function.Consumer<ThemeChangedEvent>) e -> received.add(e.themeName());
        bus.subscribe(ThemeChangedEvent.class, handler);

        bus.publish(new ThemeChangedEvent("A"));
        assertEquals(1, received.size());

        bus.unsubscribe(ThemeChangedEvent.class, handler);
        bus.publish(new ThemeChangedEvent("B"));
        assertEquals(1, received.size());
    }

    @Test
    void subscriberCount() {
        assertEquals(0, bus.subscriberCount(ThemeChangedEvent.class));
        bus.subscribe(ThemeChangedEvent.class, e -> {});
        assertEquals(1, bus.subscriberCount(ThemeChangedEvent.class));
    }

    @Test
    void differentEventTypes() {
        List<String> themeEvents = new ArrayList<>();
        List<String> borderEvents = new ArrayList<>();

        bus.subscribe(ThemeChangedEvent.class, e -> themeEvents.add(e.themeName()));
        bus.subscribe(BorderStyleChangedEvent.class, e -> borderEvents.add(e.styleName()));

        bus.publish(new ThemeChangedEvent("Solarized"));
        bus.publish(new BorderStyleChangedEvent("UNICODE_SINGLE"));

        assertEquals(1, themeEvents.size());
        assertEquals(1, borderEvents.size());
        assertEquals("Solarized", themeEvents.get(0));
        assertEquals("UNICODE_SINGLE", borderEvents.get(0));
    }
}
