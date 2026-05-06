package com.cli.tui.core;

/**
 * 滚动工具类
 */
public final class ScrollUtils {

    private ScrollUtils() {}

    /**
     * 根据光标位置计算并修正滚动偏移
     * @param cursor 当前光标位置
     * @param scrollOffset 当前滚动偏移
     * @param visibleCount 可见行数
     * @param totalCount 总行数
     * @return 修正后的滚动偏移
     */
    public static int clampScroll(int cursor, int scrollOffset, int visibleCount, int totalCount) {
        if (totalCount <= visibleCount) return 0;
        int offset = scrollOffset;
        if (cursor < offset) {
            offset = cursor;
        } else if (cursor >= offset + visibleCount) {
            offset = cursor - visibleCount + 1;
        }
        // 边界保护
        offset = Math.max(0, Math.min(offset, totalCount - visibleCount));
        return offset;
    }

    /**
     * 生成滚动指示器
     * @param hasAbove 上方是否有更多内容
     * @param hasBelow 下方是否有更多内容
     * @return 滚动指示符号
     */
    public static String scrollIndicator(boolean hasAbove, boolean hasBelow) {
        if (hasAbove && hasBelow) return "↕";
        if (hasAbove) return "↑";
        if (hasBelow) return "↓";
        return " ";
    }
}
