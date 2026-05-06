package com.cli.tui.input;

import org.jline.utils.NonBlockingReader;

import java.io.IOException;

/**
 * 统一键盘解析器
 * 处理 Windows 224/0 前缀 + ANSI ESC[ 序列 + ESC O 序列
 * 合并 ExampleApp.resolveKey() 和 TuiEventHandler.resolveKey()
 */
public final class KeyResolver {

    // 统一功能键码（1000+，避免与 ASCII 冲突）
    public static final int KEY_UP = 1000;
    public static final int KEY_DOWN = 1001;
    public static final int KEY_RIGHT = 1002;
    public static final int KEY_LEFT = 1003;
    public static final int KEY_HOME = 1004;
    public static final int KEY_END = 1005;
    public static final int KEY_PAGE_UP = 1006;
    public static final int KEY_PAGE_DOWN = 1007;
    public static final int KEY_F10 = 1010;
    public static final int KEY_SHIFT_F10 = 1011;
    public static final int KEY_CTRL_UP = 1012;
    public static final int KEY_CTRL_DOWN = 1013;
    public static final int KEY_CTRL_LEFT = 1014;
    public static final int KEY_CTRL_RIGHT = 1015;
    public static final int KEY_CTRL_SHIFT_UP = 1016;
    public static final int KEY_CTRL_SHIFT_DOWN = 1017;
    public static final int KEY_CTRL_SHIFT_LEFT = 1018;
    public static final int KEY_CTRL_SHIFT_RIGHT = 1019;

    /**
     * 解析 ANSI ESC [ 数字序列（功能键和带修饰符的方向键）
     * 支持 F10 (ESC [ 21 ~)、Shift+F10 (ESC [ 21 ; 2 ~)
     * 以及 Ctrl+方向键 (ESC [ 1 ; 5 A/B/C/D)、Ctrl+Shift+方向键 (ESC [ 1 ; 6 A/B/C/D)
     */
    private static int resolveAnsiSequence(int firstDigit, NonBlockingReader reader) throws IOException {
        StringBuilder num = new StringBuilder();
        num.append((char) firstDigit);
        // 继续读取数字位
        while (reader.available() > 0) {
            int ch = reader.read();
            if (ch >= '0' && ch <= '9') {
                num.append((char) ch);
            } else if (ch == ';') {
                // 有修饰符，如 ESC [ 1 ; 5 A 或 ESC [ 21 ; 2 ~
                StringBuilder mod = new StringBuilder();
                int endCh = -1;
                while (reader.available() > 0) {
                    int modCh = reader.read();
                    if (modCh >= '0' && modCh <= '9') {
                        mod.append((char) modCh);
                    } else {
                        endCh = modCh;
                        break;
                    }
                }
                int prefixNum;
                try {
                    prefixNum = Integer.parseInt(num.toString());
                } catch (NumberFormatException e) {
                    return 27;
                }
                int modNum = mod.length() > 0 ? Integer.parseInt(mod.toString()) : 0;

                // 方向键带修饰符序列：ESC [ 1 ; 5 A
                if (prefixNum == 1 && endCh >= 'A' && endCh <= 'D') {
                    return switch (modNum) {
                        case 5 -> switch (endCh) {
                            case 'A' -> KEY_CTRL_UP;
                            case 'B' -> KEY_CTRL_DOWN;
                            case 'C' -> KEY_CTRL_RIGHT;
                            case 'D' -> KEY_CTRL_LEFT;
                            default -> 27;
                        };
                        case 6 -> switch (endCh) {
                            case 'A' -> KEY_CTRL_SHIFT_UP;
                            case 'B' -> KEY_CTRL_SHIFT_DOWN;
                            case 'C' -> KEY_CTRL_SHIFT_RIGHT;
                            case 'D' -> KEY_CTRL_SHIFT_LEFT;
                            default -> 27;
                        };
                        default -> 27;
                    };
                }

                // 功能键带修饰符序列：ESC [ 21 ; 2 ~
                if (endCh == '~') {
                    return switch (prefixNum) {
                        case 21 -> modNum == 2 ? KEY_SHIFT_F10 : KEY_F10;
                        default -> 27;
                    };
                }
                return 27;
            } else if (ch == '~') {
                // 无修饰符功能键，如 ESC [ 21 ~
                int fnNum;
                try {
                    fnNum = Integer.parseInt(num.toString());
                } catch (NumberFormatException e) {
                    return 27;
                }
                return switch (fnNum) {
                    case 21 -> KEY_F10;
                    default -> 27;
                };
            } else if (ch >= 'A' && ch <= 'D') {
                // 无修饰符方向键但以数字开头（如 ESC [ 1 A，不常见）
                int n;
                try {
                    n = Integer.parseInt(num.toString());
                } catch (NumberFormatException e) {
                    return 27;
                }
                if (n == 1) {
                    return switch (ch) {
                        case 'A' -> KEY_UP;
                        case 'B' -> KEY_DOWN;
                        case 'C' -> KEY_RIGHT;
                        case 'D' -> KEY_LEFT;
                        default -> 27;
                    };
                }
                return 27;
            } else {
                break;
            }
        }
        return 27;
    }

    private KeyResolver() {}

    /**
     * 解析原始按键值为统一键码
     * @param rawKey 从 NonBlockingReader 读取的原始值
     * @param reader NonBlockingReader 实例（用于读取序列后续字节）
     * @return 统一键码
     */
    public static int resolveKey(int rawKey, NonBlockingReader reader) throws IOException {
        // Windows: 方向键前缀 224 或 0
        if (rawKey == 224 || rawKey == 0) {
            int code = reader.read();
            if (code == -1) return rawKey;
            return switch (code) {
                case 72 -> KEY_UP;
                case 80 -> KEY_DOWN;
                case 77 -> KEY_RIGHT;
                case 75 -> KEY_LEFT;
                case 71 -> KEY_HOME;
                case 79 -> KEY_END;
                case 73 -> KEY_PAGE_UP;
                case 81 -> KEY_PAGE_DOWN;
                default -> rawKey;
            };
        }

        // ESC 键或 ANSI 转义序列
        if (rawKey == 27) {
            // 等待 50ms 让序列字节到达缓冲区
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (reader.available() >= 2) {
                int next = reader.read();
                int third = reader.read();
                if (next == 91) {  // '['
                    // 处理功能键序列（如 ESC [ 21 ~ 或 ESC [ 21 ; 2 ~）
                    if (third >= '0' && third <= '9') {
                        int code = resolveAnsiSequence(third, reader);
                        if (code != 27) return code;
                    }
                    return switch (third) {
                        case 65 -> KEY_UP;
                        case 66 -> KEY_DOWN;
                        case 67 -> KEY_RIGHT;
                        case 68 -> KEY_LEFT;
                        case 72 -> KEY_HOME;
                        case 70 -> KEY_END;
                        case 53 -> {
                            // Page Up (ESC [ 5 ~)
                            if (reader.available() > 0) reader.read();
                            yield KEY_PAGE_UP;
                        }
                        case 54 -> {
                            // Page Down (ESC [ 6 ~)
                            if (reader.available() > 0) reader.read();
                            yield KEY_PAGE_DOWN;
                        }
                        default -> 27;
                    };
                }
                // ESC O 序列 (某些终端的功能键)
                if (next == 79) {
                    return switch (third) {
                        case 65 -> KEY_UP;
                        case 66 -> KEY_DOWN;
                        case 67 -> KEY_RIGHT;
                        case 68 -> KEY_LEFT;
                        case 72 -> KEY_HOME;
                        case 70 -> KEY_END;
                        default -> 27;
                    };
                }
            }
            return 27;  // 单独的 ESC 键
        }

        return rawKey;
    }

    /** 判断是否为方向键 */
    public static boolean isArrowKey(int key) {
        return key >= KEY_UP && key <= KEY_LEFT;
    }

    /** 判断是否为功能键（1000+） */
    public static boolean isFunctionKey(int key) {
        return key >= KEY_UP;
    }
}
