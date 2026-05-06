package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.input.KeyResolver;

/**
 * 编辑框组件
 * 支持光标移动、文本选择、剪贴板、按单词移动
 */
public class EditBox extends BaseComponent {

    private String label;
    private String value = "";
    private int maxLength;
    private int cursorPos = 0;
    private int displayOffset = 0;
    private boolean password = false;

    // 选择范围（-1 表示无选择）
    private int selectionStart = -1;
    private int selectionEnd = -1;

    // 内部剪贴板
    private static String clipboard = "";

    public EditBox(String label, int maxLength) {
        super("EditBox", maxLength + label.length() + 4, 1);
        this.label = label;
        this.maxLength = maxLength;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value != null ? value : "";
        this.cursorPos = Math.min(this.value.length(), cursorPos);
        clearSelection();
        adjustDisplayOffset();
        markDirty();
    }

    public boolean hasSelection() {
        return selectionStart >= 0 && selectionEnd >= 0 && selectionStart != selectionEnd;
    }

    public String getSelectedText() {
        if (!hasSelection()) return "";
        int start = Math.min(selectionStart, selectionEnd);
        int end = Math.max(selectionStart, selectionEnd);
        return value.substring(start, end);
    }

    private void clearSelection() {
        selectionStart = -1;
        selectionEnd = -1;
    }

    private void setSelection(int start, int end) {
        selectionStart = Math.max(0, Math.min(start, value.length()));
        selectionEnd = Math.max(0, Math.min(end, value.length()));
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String displayValue = password ? "*".repeat(value.length()) : value;
        int editableWidth = maxLength;

        String visible;
        if (displayValue.length() <= editableWidth) {
            visible = displayValue;
            displayOffset = 0;
        } else {
            int start = Math.min(displayOffset, displayValue.length() - editableWidth);
            visible = displayValue.substring(start, Math.min(start + editableWidth, displayValue.length()));
            displayOffset = start;
        }

        output.append(label).append(" ");
        output.append("[");

        // 渲染可见区域，处理选择和光标
        for (int i = 0; i < editableWidth; i++) {
            int globalIdx = displayOffset + i;
            boolean isCursor = focused && globalIdx == cursorPos;
            boolean isSelected = focused && isInSelection(globalIdx);

            char ch = (i < visible.length()) ? visible.charAt(i) : ' ';

            if (isSelected) {
                output.append(AnsiEscapes.REVERSE);
            }
            if (isCursor) {
                output.append(AnsiEscapes.REVERSE);
            }
            output.append(ch);
            if (isSelected || isCursor) {
                output.append(AnsiEscapes.RESET);
            }
        }

        output.append("]");
        return output.toString();
    }

    private boolean isInSelection(int idx) {
        if (!hasSelection()) return false;
        int start = Math.min(selectionStart, selectionEnd);
        int end = Math.max(selectionStart, selectionEnd);
        return idx >= start && idx < end;
    }

    @Override
    public boolean handleKey(int key) {
        if (!focused) return false;

        // Ctrl+A = 全选
        if (key == 1) {
            selectionStart = 0;
            selectionEnd = value.length();
            cursorPos = value.length();
            adjustDisplayOffset();
            markDirty();
            return true;
        }

        // Ctrl+C = 复制
        if (key == 3) {
            if (hasSelection()) {
                clipboard = getSelectedText();
            }
            return true;
        }

        // Ctrl+X = 剪切
        if (key == 24) {
            if (hasSelection()) {
                clipboard = getSelectedText();
                deleteSelection();
                markDirty();
            }
            return true;
        }

        // Ctrl+V = 粘贴
        if (key == 22) {
            deleteSelection();
            if (!clipboard.isEmpty() && value.length() < maxLength) {
                int available = maxLength - value.length();
                String toPaste = clipboard.substring(0, Math.min(clipboard.length(), available));
                value = value.substring(0, cursorPos) + toPaste + value.substring(cursorPos);
                cursorPos += toPaste.length();
            }
            clearSelection();
            adjustDisplayOffset();
            markDirty();
            return true;
        }

        return switch (key) {
            case KeyResolver.KEY_LEFT -> {
                if (cursorPos > 0) {
                    cursorPos--;
                }
                clearSelection();
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            case KeyResolver.KEY_RIGHT -> {
                if (cursorPos < value.length()) {
                    cursorPos++;
                }
                clearSelection();
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            case KeyResolver.KEY_CTRL_LEFT -> {
                // 按单词向左移动
                cursorPos = prevWordPos(cursorPos);
                clearSelection();
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            case KeyResolver.KEY_CTRL_RIGHT -> {
                // 按单词向右移动
                cursorPos = nextWordPos(cursorPos);
                clearSelection();
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            case com.cli.tui.input.KeyEvent.VK_HOME -> {
                cursorPos = 0;
                clearSelection();
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            case com.cli.tui.input.KeyEvent.VK_END -> {
                cursorPos = value.length();
                clearSelection();
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            case com.cli.tui.input.KeyEvent.VK_BACKSPACE -> {
                if (hasSelection()) {
                    deleteSelection();
                } else if (cursorPos > 0) {
                    value = value.substring(0, cursorPos - 1) + value.substring(cursorPos);
                    cursorPos--;
                }
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            case com.cli.tui.input.KeyEvent.VK_DELETE -> {
                if (hasSelection()) {
                    deleteSelection();
                } else if (cursorPos < value.length()) {
                    value = value.substring(0, cursorPos) + value.substring(cursorPos + 1);
                }
                adjustDisplayOffset();
                markDirty();
                yield true;
            }
            default -> {
                if (key >= 32 && key < 127 && value.length() < maxLength) {
                    deleteSelection();
                    char c = (char) key;
                    value = value.substring(0, cursorPos) + c + value.substring(cursorPos);
                    cursorPos++;
                    adjustDisplayOffset();
                    markDirty();
                }
                yield true;
            }
        };
    }

    private void deleteSelection() {
        if (!hasSelection()) return;
        int start = Math.min(selectionStart, selectionEnd);
        int end = Math.max(selectionStart, selectionEnd);
        value = value.substring(0, start) + value.substring(end);
        cursorPos = start;
        clearSelection();
        adjustDisplayOffset();
    }

    private int prevWordPos(int pos) {
        if (pos <= 0) return 0;
        // 跳过当前单词前的空格
        int i = pos - 1;
        while (i > 0 && value.charAt(i) == ' ') i--;
        // 跳到单词开头
        while (i > 0 && value.charAt(i - 1) != ' ') i--;
        return i;
    }

    private int nextWordPos(int pos) {
        if (pos >= value.length()) return value.length();
        // 跳过当前单词
        int i = pos;
        while (i < value.length() && value.charAt(i) != ' ') i++;
        // 跳过空格
        while (i < value.length() && value.charAt(i) == ' ') i++;
        return i;
    }

    private void adjustDisplayOffset() {
        int visibleWidth = maxLength;
        if (cursorPos < displayOffset) {
            displayOffset = cursorPos;
        } else if (cursorPos > displayOffset + visibleWidth) {
            displayOffset = Math.max(0, cursorPos - visibleWidth);
        }
    }

    public EditBox setPassword(boolean password) {
        this.password = password;
        markDirty();
        return this;
    }
}
