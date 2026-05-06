package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.core.ScrollUtils;
import com.cli.tui.event.SelectionChangedEvent;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 交互式表格组件
 * 支持标题栏、表头、数据行、光标移动、滚动等常用功能
 */
public class TableComponent extends BaseComponent {

    public static final String ALIGN_LEFT = "L";
    public static final String ALIGN_RIGHT = "R";
    public static final String ALIGN_CENTER = "C";

    private final int visibleRows;
    private int[] colWidths;
    private int totalWidth;
    private int panelWidth = 0;

    private int scrollOffset = 0;
    private int cursorRow = 0;
    private List<String[]> allRows = new ArrayList<>();
    private List<Consumer<String[]>> rowActions = new ArrayList<>();
    private boolean colWidthsAdjusted = false;

    private String title = null;
    private String[] headers = null;
    private String[] footerInfo = null;

    private String borderColor = "";
    private String headerColor = "";
    private String cursorColor = "";
    private String dimColor = "";
    private boolean showBottomBorder = true;
    private boolean showHeaderDivider = true;

    private Consumer<Integer> onCursorChange = null;
    private Runnable onEnter = null;
    private Function<String[], String> rowColorFn = null;
    private String[] columnAligns = null;

    public TableComponent(int visibleRows, int... colWidths) {
        super("TableComponent", 0, visibleRows + 3);
        this.visibleRows = visibleRows;
        this.colWidths = colWidths;
        this.totalWidth = calcTotalWidth(colWidths);
    }

    public TableComponent panelWidth(int panelWidth) {
        this.panelWidth = panelWidth;
        this.colWidthsAdjusted = false;
        return this;
    }

    public TableComponent showBottomBorder(boolean show) {
        this.showBottomBorder = show;
        return this;
    }

    public TableComponent showHeaderDivider(boolean show) {
        this.showHeaderDivider = show;
        return this;
    }

    public TableComponent title(String title) {
        this.title = title;
        return this;
    }

    public TableComponent headers(String... headers) {
        this.headers = headers;
        return this;
    }

    public TableComponent footer(String... footer) {
        this.footerInfo = footer;
        return this;
    }

    public TableComponent colors(String border, String header, String dim, String cursor) {
        this.borderColor = border;
        this.headerColor = header;
        this.dimColor = dim;
        this.cursorColor = cursor;
        return this;
    }

    public TableComponent onCursorChange(Consumer<Integer> callback) {
        this.onCursorChange = callback;
        return this;
    }

    public TableComponent onEnter(Runnable callback) {
        this.onEnter = callback;
        return this;
    }

    /** 使用 ThemeColors 设置颜色（替代4个独立颜色参数） */
    public TableComponent theme(ThemeColors colors) {
        this.borderColor = colors.borderFgAnsi();
        this.headerColor = colors.accentFgAnsi();
        this.cursorColor = colors.highlightBgAnsi();
        this.dimColor = colors.mutedFgAnsi();
                markDirty();
        return this;
    }

    /** 每行可设颜色函数 */
    public TableComponent rowColor(Function<String[], String> colorFn) {
        this.rowColorFn = colorFn;
        return this;
    }

    /** 设置每列对齐方式（ALIGN_LEFT/ALIGN_RIGHT/ALIGN_CENTER） */
    public TableComponent columnAligns(String... aligns) {
        this.columnAligns = aligns;
        return this;
    }

    public TableComponent addRow(String... cells) {
        allRows.add(cells);
        rowActions.add(null);
                markDirty();
        return this;
    }

    public TableComponent addRow(Consumer<String[]> action, String... cells) {
        allRows.add(cells);
        rowActions.add(action);
                markDirty();
        return this;
    }

    public TableComponent clearRows() {
        allRows.clear();
        rowActions.clear();
        cursorRow = 0;
        scrollOffset = 0;
                markDirty();
        return this;
    }

    public int getRowCount() {
        return allRows.size();
    }

    public void setCursor(int row) {
        if (allRows.isEmpty()) {
            cursorRow = 0;
            return;
        }
        if (row < 0) row = 0;
        if (row >= allRows.size()) row = Math.max(0, allRows.size() - 1);

        int oldRow = cursorRow;
        cursorRow = row;
        scrollOffset = ScrollUtils.clampScroll(cursorRow, scrollOffset, visibleRows, allRows.size());

        if (onCursorChange != null) {
            onCursorChange.accept(cursorRow);
        }
        if (oldRow != cursorRow) {
            String[] selectedRow = cursorRow < allRows.size() ? allRows.get(cursorRow) : null;
            fireEvent(new SelectionChangedEvent(name, oldRow, cursorRow, selectedRow));
        }
    }

    public int getCursor() {
        return cursorRow;
    }

    public void moveUp() {
        if (cursorRow > 0) setCursor(cursorRow - 1);
    }

    public void moveDown() {
        if (cursorRow < allRows.size() - 1) setCursor(cursorRow + 1);
    }

    public void movePageUp() {
        setCursor(cursorRow - visibleRows);
    }

    public void movePageDown() {
        setCursor(cursorRow + visibleRows);
    }

    public void moveToTop() {
        setCursor(0);
    }

    public void moveToBottom() {
        setCursor(allRows.size() - 1);
    }

    public void executeEnter() {
        int idx = cursorRow - scrollOffset;
        if (idx >= 0 && idx < rowActions.size() && rowActions.get(idx) != null) {
            rowActions.get(idx).accept(allRows.get(cursorRow));
        }
        if (onEnter != null) {
            onEnter.run();
        }
    }

    public String[] getCurrentRow() {
        if (cursorRow >= 0 && cursorRow < allRows.size()) {
            return allRows.get(cursorRow);
        }
        return null;
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_UP -> { moveUp(); yield true; }
            case com.cli.tui.input.KeyResolver.KEY_DOWN -> { moveDown(); yield true; }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_UP -> { movePageUp(); yield true; }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_DOWN -> { movePageDown(); yield true; }
            case 'g' -> { moveToTop(); yield true; }
            case 'G' -> { moveToBottom(); yield true; }
            case '\n', '\r' -> { executeEnter(); yield true; }
            default -> false;
        };
    }

    @Override
    protected String doRender() {
        if (panelWidth > 0) {
            adjustColWidths();
        }

        this.width = totalWidth;
        StringBuilder sb = new StringBuilder();

        int innerW = totalWidth - 2;
        String hStr = String.valueOf(borderChars.horizontal());
        sb.append(borderColor).append(borderChars.topLeft()).append(hStr.repeat(innerW)).append(borderChars.topRight()).append(RESET).append("\n");

        if (title != null) {
            sb.append(borderColor).append(borderChars.vertical()).append(RESET)
              .append(" ").append(AnsiEscapes.BOLD).append(centerText(title, innerW - 2)).append(RESET)
              .append(" ").append(borderColor).append(borderChars.vertical()).append(RESET).append("\n");
        }

        if (headers != null) {
            sb.append(renderHeader());
        }

        sb.append(renderRows());

        if (footerInfo != null) {
            sb.append(renderFooter());
        }

        if (showBottomBorder) {
            sb.append(renderBottomBorder());
        }

        return sb.toString();
    }

    private String renderHeader() {
        int innerW = totalWidth - 2;
        String hStr = String.valueOf(borderChars.horizontal());
        StringBuilder sb = new StringBuilder();
        if (title != null) {
            sb.append(borderColor).append(borderChars.tRight()).append(hStr.repeat(innerW)).append(borderChars.tLeft()).append(RESET).append("\n");
        }
        sb.append(borderColor).append(borderChars.vertical()).append(RESET);

        for (int i = 0; i < colWidths.length; i++) {
            String h = (headers != null && i < headers.length) ? headers[i] : "";
            sb.append(AnsiEscapes.BOLD).append(headerColor).append(" ")
              .append(align(h, colWidths[i], getAlign(i)))
              .append(RESET).append(" ");
            if (i == colWidths.length - 1) {
                sb.append(borderColor).append(borderChars.vertical()).append(RESET);
            }
        }
        sb.append("\n");

        if (showHeaderDivider && !allRows.isEmpty()) {
            sb.append(borderColor).append(borderChars.tRight()).append(hStr.repeat(innerW)).append(borderChars.tLeft()).append(RESET).append("\n");
        }

        return sb.toString();
    }

    private String renderRows() {
        StringBuilder sb = new StringBuilder();
        int start = scrollOffset;
        int end = Math.min(start + visibleRows, allRows.size());

        for (int i = start; i < end; i++) {
            String[] row = allRows.get(i);
            boolean isCursor = (i == cursorRow);
            sb.append(renderRow(row, isCursor));
        }

        return sb.toString();
    }

    private String renderRow(String[] row, boolean isCursor) {
        StringBuilder sb = new StringBuilder();
        sb.append(borderColor).append(borderChars.vertical()).append(RESET);

        // 行颜色：优先使用 rowColorFn，否则光标行用 cursorColor
        String rowColor = isCursor ? cursorColor : "";
        if (!isCursor && rowColorFn != null && row != null) {
            String customColor = rowColorFn.apply(row);
            if (customColor != null && !customColor.isEmpty()) {
                rowColor = customColor;
            }
        }

        for (int i = 0; i < colWidths.length; i++) {
            String cell = (row != null && i < row.length) ? row[i] : "";
            if (isCursor) {
                sb.append(cursorColor).append(" ")
                  .append(align(cell, colWidths[i], getAlign(i)))
                  .append(" ");
                if (i == colWidths.length - 1) {
                    sb.append(RESET).append(borderColor).append(borderChars.vertical()).append(RESET);
                }
            } else {
                sb.append(rowColor).append(" ")
                  .append(align(cell, colWidths[i], getAlign(i)))
                  .append(" ").append(RESET);
                if (i == colWidths.length - 1) {
                    sb.append(borderColor).append(borderChars.vertical()).append(RESET);
                }
            }
        }
        sb.append("\n");
        return sb.toString();
    }

    private String renderFooter() {
        int innerW = totalWidth - 2;
        String hStr = String.valueOf(borderChars.horizontal());
        if (footerInfo == null || footerInfo.length == 0) {
            return borderColor + borderChars.bottomLeft() + hStr.repeat(innerW) + borderChars.bottomRight() + RESET + "\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(borderColor).append(borderChars.bottomLeft()).append(hStr.repeat(innerW)).append(borderChars.bottomRight()).append(RESET).append("\n");
        sb.append(borderColor).append(borderChars.vertical()).append(RESET);

        for (int i = 0; i < colWidths.length && i < footerInfo.length; i++) {
            sb.append(dimColor).append(" ")
              .append(align(footerInfo[i], colWidths[i], getAlign(i)))
              .append(RESET).append(" ");
            if (i == colWidths.length - 1) {
                sb.append(borderColor).append(borderChars.vertical()).append(RESET);
            }
        }
        for (int i = footerInfo.length; i < colWidths.length; i++) {
            sb.append(dimColor).append(" ")
              .append(" ".repeat(colWidths[i]))
              .append(RESET).append(" ");
            if (i == colWidths.length - 1) {
                sb.append(borderColor).append(borderChars.vertical()).append(RESET);
            }
        }
        sb.append("\n");
        return sb.toString();
    }

    private String renderBottomBorder() {
        int innerW = totalWidth - 2;
        String hStr = String.valueOf(borderChars.horizontal());
        return borderColor + borderChars.bottomLeft() + hStr.repeat(innerW) + borderChars.bottomRight() + RESET + "\n";
    }

    private String getAlign(int colIndex) {
        if (columnAligns != null && colIndex < columnAligns.length) {
            return columnAligns[colIndex];
        }
        return ALIGN_LEFT;
    }

    private String align(String text, int width, String alignment) {
        if (text == null) text = "";
        // 使用 displayWidth 正确计算 CJK 字符宽度（计2列）
        int displayW = AnsiUtils.displayWidth(text);

        if (displayW > width) {
            text = AnsiUtils.truncateToWidth(text, width - 1) + "…";
            displayW = width;
        }

        int padding = width - displayW;
        return switch (alignment) {
            case ALIGN_RIGHT -> " ".repeat(padding) + text;
            case ALIGN_CENTER -> " ".repeat(padding / 2) + text + " ".repeat(padding - padding / 2);
            default -> text + " ".repeat(padding);
        };
    }

    private String centerText(String s, int width) {
        return AnsiUtils.centerText(s, width);
    }

    private String truncateToWidth(String s, int width) {
        return AnsiUtils.truncateToWidth(s, width);
    }

    private void adjustColWidths() {
        int originalWidth = calcTotalWidth(colWidths);
        if (originalWidth == panelWidth) {
            totalWidth = originalWidth;
            colWidthsAdjusted = true;
            return;
        }

        int diff = originalWidth - panelWidth;
        colWidths = colWidths.clone();

        if (diff > 0) {
            // 需要缩小：从最后一列开始减小（最小 3 字符）
            for (int i = colWidths.length - 1; i >= 0 && diff > 0; i--) {
                int reduce = Math.min(diff, colWidths[i] - 3);
                if (reduce > 0) {
                    colWidths[i] -= reduce;
                    diff -= reduce;
                }
            }
            totalWidth = calcTotalWidth(colWidths);
        } else {
            // 需要增大：扩展最后一列
            colWidths[colWidths.length - 1] += (-diff);
            totalWidth = calcTotalWidth(colWidths);
        }

        colWidthsAdjusted = true;
    }

    private int calcTotalWidth(int... widths) {
        int w = 2; // 左右边框
        for (int cw : widths) {
            w += cw + 2; // 空格 + 内容 + 空格
        }
        return w;
    }

    public int getTotalWidth() {
        return totalWidth;
    }

    public int getVisibleRows() {
        return visibleRows;
    }

    public boolean hasMoreAbove() {
        return scrollOffset > 0;
    }

    public boolean hasMoreBelow() {
        return scrollOffset + visibleRows < allRows.size();
    }
}
