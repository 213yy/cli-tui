package com.cli.tui.component;

import com.cli.tui.event.SelectionChangedEvent;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTabsTest {

    private CategoryTabs tabs;

    @BeforeEach
    void setUp() {
        tabs = new CategoryTabs(80);
        tabs.addTab("Tab A", 5);
        tabs.addTab("Tab B", 10);
        tabs.addTab("Tab C", 0);
        tabs.theme(ThemeColors.defaultColors());
    }

    @Test
    void testInitialSelection() {
        assertEquals(0, tabs.getSelectedIndex());
        assertEquals("Tab A", tabs.getSelectedLabel());
    }

    @Test
    void testSetSelectedIndex() {
        tabs.setSelectedIndex(2);
        assertEquals(2, tabs.getSelectedIndex());
        assertEquals("Tab C", tabs.getSelectedLabel());
    }

    @Test
    void testSetSelectedIndexOutOfBounds() {
        tabs.setSelectedIndex(10);
        assertEquals(0, tabs.getSelectedIndex()); // 不变
    }

    @Test
    void testHandleKeyRight() {
        boolean consumed = tabs.handleKey(KeyResolver.KEY_RIGHT);
        assertTrue(consumed);
        assertEquals(1, tabs.getSelectedIndex());
    }

    @Test
    void testHandleKeyLeft() {
        tabs.setSelectedIndex(2);
        boolean consumed = tabs.handleKey(KeyResolver.KEY_LEFT);
        assertTrue(consumed);
        assertEquals(1, tabs.getSelectedIndex());
    }

    @Test
    void testHandleKeyVimL() {
        tabs.handleKey('l');
        assertEquals(1, tabs.getSelectedIndex());
    }

    @Test
    void testHandleKeyVimH() {
        tabs.setSelectedIndex(1);
        tabs.handleKey('h');
        assertEquals(0, tabs.getSelectedIndex());
    }

    @Test
    void testHandleKeyAtLeftBoundary() {
        tabs.handleKey(KeyResolver.KEY_LEFT);
        assertEquals(0, tabs.getSelectedIndex()); // 不变
    }

    @Test
    void testHandleKeyAtRightBoundary() {
        tabs.setSelectedIndex(2);
        tabs.handleKey(KeyResolver.KEY_RIGHT);
        assertEquals(2, tabs.getSelectedIndex()); // 不变
    }

    @Test
    void testTabCount() {
        assertEquals(3, tabs.tabCount());
    }

    @Test
    void testFireEventOnTabChange() {
        List<SelectionChangedEvent> events = new ArrayList<>();
        tabs.addEventListener(SelectionChangedEvent.class, events::add);
        tabs.handleKey(KeyResolver.KEY_RIGHT);

        assertEquals(1, events.size());
        assertEquals("CategoryTabs", events.get(0).source());
        assertEquals(0, events.get(0).oldIndex());
        assertEquals(1, events.get(0).newIndex());
        assertEquals("Tab B", events.get(0).selectedItem());
    }

    @Test
    void testNoEventWhenAtBoundary() {
        List<SelectionChangedEvent> events = new ArrayList<>();
        tabs.addEventListener(SelectionChangedEvent.class, events::add);
        tabs.handleKey(KeyResolver.KEY_LEFT); // 已经在最左

        assertTrue(events.isEmpty());
    }

    @Test
    void testRender() {
        String output = tabs.render();
        assertNotNull(output);
        assertTrue(output.contains("Tab A"));
        assertTrue(output.contains("Tab B"));
        assertTrue(output.contains("Tab C"));
    }

    @Test
    void testAddTabFluent() {
        CategoryTabs result = tabs.addTab("Tab D", 3);
        assertSame(tabs, result);
        assertEquals(4, tabs.tabCount());
    }
}
