package com.cli.tui.component;

import com.cli.tui.theme.ThemeColors;

/**
 * 滚动条组件 - 支持垂直和水平方向的独立滚动指示器
 * 使用 borderChars 的 vertical/horizontal 作为轨道字符，支持 BorderStyle 切换
 */
public class ScrollBar extends BaseComponent {

    /** 方向：'V' 垂直 / 'H' 水平 */
    private char orientation;
    private int totalItems;
    private int visibleItems;
    private int scrollOffset;
    private String thumbColor = "";
    private String trackColor = "";

    public ScrollBar(char orientation, int visibleItems) {
        super("ScrollBar", orientation == 'H' ? visibleItems : 1, orientation == 'V' ? visibleItems : 1);
        this.orientation = (orientation == 'H' || orientation == 'h') ? 'H' : 'V';
        this.visibleItems = visibleItems;
        this.totalItems = visibleItems;
        this.scrollOffset = 0;
    }

    /**
     * 设置滚动参数
     * @param total 总项目数
     * @param visible 可见项目数
     * @param offset 当前滚动偏移
     */
    public void setValues(int total, int visible, int offset) {
        this.totalItems = Math.max(0, total);
        this.visibleItems = Math.max(0, visible);
        int maxOffset = Math.max(0, totalItems - visibleItems);
        this.scrollOffset = Math.max(0, Math.min(offset, maxOffset));

        if (orientation == 'H') {
            resize(visibleItems, 1);
        } else {
            resize(1, visibleItems);
        }
    }

    /** 设置主题颜色（滑块用 accentFg，轨道用 mutedFg） */
    public ScrollBar theme(ThemeColors colors) {
        this.themeColors = colors;
        if (colors != null) {
            this.thumbColor = colors.accentFgAnsi();
            this.trackColor = colors.mutedFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        if (orientation == 'V') {
            renderVertical();
        } else {
            renderHorizontal();
        }
        return output.toString();
    }

    /** 渲染垂直滚动条 */
    private void renderVertical() {
        char trackChar = borderChars.vertical();
        String thumb = "█";
        String topArrow = "▲";
        String bottomArrow = "▼";

        if (visibleItems <= 0) {
            return;
        }

        if (visibleItems == 1) {
            output.append(trackColor).append(bottomArrow).append(RESET);
            return;
        }

        int trackLength = visibleItems - 2;

        output.append(trackColor).append(topArrow).append(RESET).append('\n');

        if (totalItems <= visibleItems || trackLength <= 0) {
            // 无需滚动，轨道全部使用轨道字符填充
            for (int i = 0; i < trackLength; i++) {
                output.append(trackColor).append(trackChar).append(RESET).append('\n');
            }
        } else {
            int thumbLength = Math.max(1, visibleItems * trackLength / totalItems);
            if (thumbLength > trackLength) {
                thumbLength = trackLength;
            }
            int maxOffset = totalItems - visibleItems;
            int thumbStart = (scrollOffset * (trackLength - thumbLength)) / maxOffset;

            for (int i = 0; i < trackLength; i++) {
                if (i >= thumbStart && i < thumbStart + thumbLength) {
                    output.append(thumbColor).append(thumb).append(RESET).append('\n');
                } else {
                    output.append(trackColor).append(trackChar).append(RESET).append('\n');
                }
            }
        }

        output.append(trackColor).append(bottomArrow).append(RESET);
    }

    /** 渲染水平滚动条 */
    private void renderHorizontal() {
        char trackChar = borderChars.horizontal();
        String thumb = "█";
        String leftArrow = "◀";
        String rightArrow = "▶";

        if (visibleItems <= 0) {
            return;
        }

        if (visibleItems == 1) {
            output.append(trackColor).append(rightArrow).append(RESET);
            return;
        }

        int trackLength = visibleItems - 2;

        output.append(trackColor).append(leftArrow).append(RESET);

        if (totalItems <= visibleItems || trackLength <= 0) {
            for (int i = 0; i < trackLength; i++) {
                output.append(trackColor).append(trackChar).append(RESET);
            }
        } else {
            int thumbLength = Math.max(1, visibleItems * trackLength / totalItems);
            if (thumbLength > trackLength) {
                thumbLength = trackLength;
            }
            int maxOffset = totalItems - visibleItems;
            int thumbStart = (scrollOffset * (trackLength - thumbLength)) / maxOffset;

            for (int i = 0; i < trackLength; i++) {
                if (i >= thumbStart && i < thumbStart + thumbLength) {
                    output.append(thumbColor).append(thumb).append(RESET);
                } else {
                    output.append(trackColor).append(trackChar).append(RESET);
                }
            }
        }

        output.append(trackColor).append(rightArrow).append(RESET);
    }

    @Override
    public boolean handleKey(int key) {
        int maxOffset = Math.max(0, totalItems - visibleItems);
        if (maxOffset <= 0) {
            return false;
        }
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_UP -> {
                if (orientation == 'V') {
                    scrollOffset = Math.max(0, scrollOffset - 1);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN -> {
                if (orientation == 'V') {
                    scrollOffset = Math.min(maxOffset, scrollOffset + 1);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_LEFT -> {
                if (orientation == 'H') {
                    scrollOffset = Math.max(0, scrollOffset - 1);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT -> {
                if (orientation == 'H') {
                    scrollOffset = Math.min(maxOffset, scrollOffset + 1);
                }
                yield true;
            }
            default -> false;
        };
    }

    public char getOrientation() {
        return orientation;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getVisibleItems() {
        return visibleItems;
    }

    public int getScrollOffset() {
        return scrollOffset;
    }
}
