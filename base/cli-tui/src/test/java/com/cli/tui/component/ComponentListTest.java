package com.cli.tui.component;

import com.cli.tui.event.SelectionChangedEvent;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComponentListTest {

    private ComponentList list;

    @BeforeEach
    void setUp() {
        list = new ComponentList(30, 10);
        list.theme(ThemeColors.defaultColors());
        list.setItems(List.of("Item A", "Item B", "Item C", "Item D", "Item E"));
    }

    @Test
    void testInitialSelection() {
        assertEquals(0, list.getSelectedIndex());
        assertEquals("Item A", list.getSelectedItem());
    }

    @Test
    void testSetSelectedIndex() {
        list.setSelectedIndex(3);
        assertEquals(3, list.getSelectedIndex());
        assertEquals("Item D", list.getSelectedItem());
    }

    @Test
    void testSetSelectedIndexOutOfBounds() {
        list.setSelectedIndex(10);
        assertEquals(0, list.getSelectedIndex()); // 不变
    }

    @Test
    void testSetSelectedIndexNegative() {
        list.setSelectedIndex(-1);
        assertEquals(0, list.getSelectedIndex()); // 不变
    }

    @Test
    void testHandleKeyDown() {
        boolean consumed = list.handleKey(KeyResolver.KEY_DOWN);
        assertTrue(consumed);
        assertEquals(1, list.getSelectedIndex());
    }

    @Test
    void testHandleKeyUp() {
        list.setSelectedIndex(2);
        boolean consumed = list.handleKey(KeyResolver.KEY_UP);
        assertTrue(consumed);
        assertEquals(1, list.getSelectedIndex());
    }

    @Test
    void testHandleKeyVimJ() {
        list.handleKey('j');
        assertEquals(1, list.getSelectedIndex());
        list.handleKey('j');
        assertEquals(2, list.getSelectedIndex());
    }

    @Test
    void testHandleKeyVimK() {
        list.setSelectedIndex(2);
        list.handleKey('k');
        assertEquals(1, list.getSelectedIndex());
    }

    @Test
    void testHandleKeyAtTop() {
        list.handleKey(KeyResolver.KEY_UP);
        assertEquals(0, list.getSelectedIndex()); // 不变
    }

    @Test
    void testHandleKeyAtBottom() {
        list.setSelectedIndex(4);
        list.handleKey(KeyResolver.KEY_DOWN);
        assertEquals(4, list.getSelectedIndex()); // 不变
    }

    @Test
    void testPageDown() {
        list.handleKey(KeyResolver.KEY_PAGE_DOWN);
        assertEquals(4, list.getSelectedIndex()); // 0 + visibleCount(8) > 4, 所以到末尾
    }

    @Test
    void testPageUp() {
        list.setSelectedIndex(4);
        list.handleKey(KeyResolver.KEY_PAGE_UP);
        assertEquals(0, list.getSelectedIndex()); // 4 - 8 < 0, 所以到 0
    }

    @Test
    void testOnSelectCallback() {
        List<Integer> callbacks = new ArrayList<>();
        list.onSelect(callbacks::add);
        list.handleKey(KeyResolver.KEY_DOWN);
        assertEquals(List.of(1), callbacks);
    }

    @Test
    void testFireEventOnSelectionChange() {
        List<SelectionChangedEvent> events = new ArrayList<>();
        list.addEventListener(SelectionChangedEvent.class, events::add);
        list.handleKey(KeyResolver.KEY_DOWN);

        assertEquals(1, events.size());
        assertEquals("ComponentList", events.get(0).source());
        assertEquals(0, events.get(0).oldIndex());
        assertEquals(1, events.get(0).newIndex());
        assertEquals("Item B", events.get(0).selectedItem());
    }

    @Test
    void testNoEventWhenAtBoundary() {
        List<SelectionChangedEvent> events = new ArrayList<>();
        list.addEventListener(SelectionChangedEvent.class, events::add);
        list.handleKey(KeyResolver.KEY_UP); // 已经在顶部

        assertTrue(events.isEmpty());
    }

    @Test
    void testSetItemsResetsSelection() {
        list.setSelectedIndex(3);
        list.setItems(List.of("New A", "New B"));
        assertEquals(0, list.getSelectedIndex());
    }

    @Test
    void testRenderContentLines() {
        String[] lines = list.renderContentLines(28);
        assertEquals(8, lines.length); // height(10) - 2(边框) = 8
        for (String line : lines) {
            // 每行宽度应为 28（含 ANSI 转义序列的显示宽度）
            assertTrue(line.length() > 0);
        }
    }

    @Test
    void testResize() {
        list.resize(40, 12);
        assertEquals(40, list.getWidth());
        assertEquals(12, list.getHeight());
    }

    @Test
    void testMarkDirty() {
        // 首次渲染应该执行 doRender
        String first = list.render();
        assertNotNull(first);
        // 第二次应该使用缓存
        String second = list.render();
        assertEquals(first, second);
        // markDirty 后应该重新渲染
        list.markDirty();
        String third = list.render();
        assertNotNull(third);
    }
}
