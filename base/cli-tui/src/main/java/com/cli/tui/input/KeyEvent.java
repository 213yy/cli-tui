package com.cli.tui.input;

/**
 * 键盘事件定义
 */
public final class KeyEvent {

    // 方向键
    public static final int VK_UP = 65;
    public static final int VK_DOWN = 66;
    public static final int VK_RIGHT = 67;
    public static final int VK_LEFT = 68;

    // 功能键
    public static final int VK_ENTER = 13;
    public static final int VK_ESCAPE = 27;
    public static final int VK_TAB = 9;
    public static final int VK_BACKSPACE = 127;
    public static final int VK_SPACE = 32;
    public static final int VK_DELETE = 51;  // ANSI DELETE
    public static final int VK_HOME = 72;    // ANSI HOME
    public static final int VK_END = 70;     // ANSI END
    public static final int VK_PAGE_UP = 53;
    public static final int VK_PAGE_DOWN = 54;

    // 数字和字母
    public static final int VK_0 = 48;
    public static final int VK_9 = 57;
    public static final int VK_A = 97;
    public static final int VK_Z = 122;

    // 大写字母
    public static final int VK_A_UPPER = 65;
    public static final int VK_Z_UPPER = 90;

    // 修饰键掩码
    public static final int SHIFT_MASK = 1 << 16;
    public static final int CTRL_MASK = 1 << 17;
    public static final int ALT_MASK = 1 << 18;

    private final int keyCode;
    private final char charChar;
    private final int modifiers;

    public KeyEvent(int keyCode, char charChar, int modifiers) {
        this.keyCode = keyCode;
        this.charChar = charChar;
        this.modifiers = modifiers;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public char getChar() {
        return charChar;
    }

    public int getModifiers() {
        return modifiers;
    }

    public boolean isShiftDown() {
        return (modifiers & SHIFT_MASK) != 0;
    }

    public boolean isCtrlDown() {
        return (modifiers & CTRL_MASK) != 0;
    }

    public boolean isAltDown() {
        return (modifiers & ALT_MASK) != 0;
    }

    /**
     * 检查是否为方向键
     */
    public static boolean isArrowKey(int keyCode) {
        return keyCode >= VK_LEFT && keyCode <= VK_DOWN;
    }

    /**
     * 检查是否为功能键
     */
    public static boolean isFunctionKey(int keyCode) {
        return keyCode >= 112 && keyCode <= 123; // F1-F12
    }

    /**
     * 检查是否为数字键
     */
    public static boolean isDigit(int keyCode) {
        return keyCode >= VK_0 && keyCode <= VK_9;
    }

    /**
     * 检查是否为字母键
     */
    public static boolean isLetter(int keyCode) {
        return (keyCode >= VK_A && keyCode <= VK_Z) ||
               (keyCode >= VK_A_UPPER && keyCode <= VK_Z_UPPER);
    }
}
