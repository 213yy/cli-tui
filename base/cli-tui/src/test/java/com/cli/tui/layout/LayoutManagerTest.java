package com.cli.tui.layout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LayoutManagerTest {

    @Test
    void testOverheadWithTabs() {
        LayoutManager lm = new LayoutManager();
        lm.update(120, 40, LayoutManager.OVERHEAD_WITH_TABS, 30, 1);

        assertEquals(30, lm.contentH()); // 40 - 10 = 30
        assertEquals(30, lm.listW());
        assertEquals(89, lm.previewW()); // 120 - 30 - 1 = 89
        assertEquals(28, lm.listContentW()); // 30 - 2 = 28
        assertEquals(32, lm.listTotalH()); // 30 + 2 = 32
    }

    @Test
    void testOverheadNoTabsExtra() {
        LayoutManager lm = new LayoutManager();
        lm.update(100, 30, LayoutManager.OVERHEAD_NO_TABS_EXTRA, 40, 1);

        assertEquals(21, lm.contentH()); // 30 - 9 = 21
        assertEquals(40, lm.listW());
        assertEquals(59, lm.previewW()); // 100 - 40 - 1 = 59
    }

    @Test
    void testMinimumContentHeight() {
        LayoutManager lm = new LayoutManager();
        lm.update(80, 10, LayoutManager.OVERHEAD_WITH_TABS, 30, 1);

        assertEquals(3, lm.contentH()); // max(3, 10 - 10) = 3
    }

    @Test
    void testRatioUpdate() {
        LayoutManager lm = new LayoutManager();
        lm.update(100, 30, LayoutManager.OVERHEAD_WITH_TABS, 0.25, 1);

        assertEquals(25, lm.listW()); // 100 * 0.25 = 25
        assertEquals(74, lm.previewW()); // 100 - 25 - 1 = 74
    }

    @Test
    void testRatioMinimumWidth() {
        LayoutManager lm = new LayoutManager();
        lm.update(40, 30, LayoutManager.OVERHEAD_WITH_TABS, 0.1, 1);

        assertEquals(12, lm.listW()); // max(12, 40 * 0.1) = max(12, 4) = 12
    }

    @Test
    void testSeparatorWidth() {
        LayoutManager lm = new LayoutManager();
        lm.update(100, 30, LayoutManager.OVERHEAD_WITH_TABS, 30, 2);

        assertEquals(68, lm.previewW()); // 100 - 30 - 2 = 68
    }

    @Test
    void testSmallTerminal() {
        LayoutManager lm = new LayoutManager();
        lm.update(80, 24, LayoutManager.OVERHEAD_WITH_TABS, 30, 1);

        assertEquals(14, lm.contentH()); // 24 - 10 = 14
        assertEquals(49, lm.previewW()); // 80 - 30 - 1 = 49
    }
}
