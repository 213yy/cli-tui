package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 搜索覆盖层组件
 * 居中搜索框 + 匹配结果计数
 */
public class SearchOverlay extends BaseComponent {

    private String query = "";
    private int matchCount = 0;
    private ThemeColors themeColors;

    public SearchOverlay() {
        super("SearchOverlay", 50, 3);
    }

    public SearchOverlay theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query != null ? query : ""; markDirty();}

    public void setMatchCount(int count) {
        this.matchCount = count; markDirty();}

    /**
     * 渲染到指定位置（居中）
     * @param screenW 屏幕总宽度
     * @param screenH 屏幕总高度
     * @return ANSI 字符串（含定位）
     */
    public String renderCentered(int screenW, int screenH) {
        // 计算居中位置
        int overlayW = Math.min(50, screenW - 4);
        int overlayH = 3;
        int startCol = Math.max(1, (screenW - overlayW) / 2);
        int startRow = Math.max(1, (screenH - overlayH) / 2);

        StringBuilder sb = new StringBuilder();
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String titleColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 184, 77);
        String inputColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String reset = AnsiEscapes.RESET;

        int innerW = overlayW - 2;

        // 第1行：标题 + 搜索框
        sb.append(AnsiEscapes.moveTo(startRow, startCol));
        sb.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(reset);

        sb.append(AnsiEscapes.moveTo(startRow + 1, startCol));
        sb.append(borderColor).append(borderChars.vertical()).append(reset);
        String prompt = "/ ";
        String queryDisplay = AnsiUtils.truncateToWidth(query, innerW - prompt.length() - 1);
        int qPad = innerW - prompt.length() - AnsiUtils.displayWidth(queryDisplay) - 1;
        sb.append(titleColor).append(prompt).append(reset);
        sb.append(inputColor).append(queryDisplay).append(AnsiEscapes.REVERSE).append(" ").append(reset);
        sb.append(" ".repeat(Math.max(0, qPad)));
        sb.append(borderColor).append(borderChars.vertical()).append(reset);

        // 第3行：匹配结果
        sb.append(AnsiEscapes.moveTo(startRow + 2, startCol));
        sb.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset);

        // 匹配计数（显示在搜索框下方一行）
        if (!query.isEmpty()) {
            String matchText = matchCount + " matches";
            sb.append(AnsiEscapes.moveTo(startRow + 3, startCol + 2));
            sb.append(mutedColor).append(matchText).append(reset);
        }

        return sb.toString();
    }

    @Override
    protected String doRender() {
        return renderCentered(80, 24);
    }

    @Override
    public boolean handleKey(int key) {
        // 退格
        if (key == 127 || key == 8) {
            if (!query.isEmpty()) {
                query = query.substring(0, query.length() - 1);
            }
            return true;
        }
        // 可打印字符
        if (key >= 32 && key < 127) {
            query += (char) key;
            return true;
        }
        return false;
    }
}
