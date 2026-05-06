package com.cli.tui.theme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColorTest {

    @Test
    void createColor() {
        var c = new Color(255, 128, 0);
        assertEquals(255, c.r());
        assertEquals(128, c.g());
        assertEquals(0, c.b());
    }

    @Test
    void invalidRgbThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Color(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Color(0, 256, 0));
        assertThrows(IllegalArgumentException.class, () -> new Color(0, 0, -1));
    }

    @Test
    void toFgAnsi() {
        var c = new Color(255, 0, 0);
        assertEquals("\033[38;2;255;0;0m", c.toFgAnsi());
    }

    @Test
    void toBgAnsi() {
        var c = new Color(0, 255, 0);
        assertEquals("\033[48;2;0;255;0m", c.toBgAnsi());
    }

    @Test
    void toFgBoldAnsi() {
        var c = new Color(0, 0, 255);
        assertEquals("\033[1;38;2;0;0;255m", c.toFgBoldAnsi());
    }

    @Test
    void lighten() {
        var c = new Color(100, 100, 100);
        var lighter = c.lighten(50);
        assertEquals(150, lighter.r());
        assertEquals(150, lighter.g());
        assertEquals(150, lighter.b());
    }

    @Test
    void lightenClampsAt255() {
        var c = new Color(250, 250, 250);
        var lighter = c.lighten(10);
        assertEquals(255, lighter.r());
        assertEquals(255, lighter.g());
        assertEquals(255, lighter.b());
    }

    @Test
    void darken() {
        var c = new Color(100, 100, 100);
        var darker = c.darken(50);
        assertEquals(50, darker.r());
        assertEquals(50, darker.g());
        assertEquals(50, darker.b());
    }

    @Test
    void darkenClampsAt0() {
        var c = new Color(5, 5, 5);
        var darker = c.darken(10);
        assertEquals(0, darker.r());
        assertEquals(0, darker.g());
        assertEquals(0, darker.b());
    }

    @Test
    void luminance() {
        var white = new Color(255, 255, 255);
        var black = new Color(0, 0, 0);
        assertTrue(white.luminance() > 0.9);
        assertTrue(black.luminance() < 0.01);
    }

    @Test
    void contrastFg() {
        var lightBg = new Color(255, 255, 255);
        var darkFg = lightBg.contrastFg();
        assertTrue(darkFg.luminance() < lightBg.luminance());

        var darkBg = new Color(0, 0, 0);
        var lightFg = darkBg.contrastFg();
        assertTrue(lightFg.luminance() > darkBg.luminance());
    }

    @Test
    void ofNullReturnsNull() {
        assertNull(Color.of(null));
    }

    @Test
    void ofIntArray() {
        var c = Color.of(new int[]{10, 20, 30});
        assertNotNull(c);
        assertEquals(10, c.r());
        assertEquals(20, c.g());
        assertEquals(30, c.b());
    }

    @Test
    void toRgb() {
        var c = new Color(10, 20, 30);
        int[] rgb = c.toRgb();
        assertArrayEquals(new int[]{10, 20, 30}, rgb);
    }

    @Test
    void nullSafeFgAnsi() {
        assertEquals("", Color.fgAnsi(null));
    }

    @Test
    void nullSafeBgAnsi() {
        assertEquals("", Color.bgAnsi(null));
    }

    @Test
    void toStringFormat() {
        var c = new Color(100, 200, 50);
        assertEquals("rgb(100,200,50)", c.toString());
    }

    @Test
    void equality() {
        var a = new Color(10, 20, 30);
        var b = new Color(10, 20, 30);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
