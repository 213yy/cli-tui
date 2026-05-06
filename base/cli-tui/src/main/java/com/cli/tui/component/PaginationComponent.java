package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 分页导航组件
 */
public class PaginationComponent extends BaseComponent {

    private int currentPage = 1;
    private int totalPages = 10;
    private int itemsPerPage = 20;
    private int totalItems = 200;
    private ThemeColors themeColors;
    private String activeColor = "";
    private String mutedColor = "";

    public PaginationComponent(int width) {
        super("Pagination", width, 1);
    }

    public PaginationComponent setCurrentPage(int page) {
        this.currentPage = Math.max(1, Math.min(totalPages, page));
                markDirty();
        return this;
    }

    public PaginationComponent setTotalPages(int total) {
        this.totalPages = Math.max(1, total);
                markDirty();
        return this;
    }

    public PaginationComponent setItemsPerPage(int items) {
        this.itemsPerPage = Math.max(1, items);
                markDirty();
        return this;
    }

    public PaginationComponent setTotalItems(int total) {
        this.totalItems = total;
        this.totalPages = (int) Math.ceil((double) total / itemsPerPage);
        if (totalPages < 1) totalPages = 1;
                markDirty();
        return this;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    /** 设置主题颜色 */
    public PaginationComponent theme(ThemeColors colors) {
        this.themeColors = colors;
        if (colors != null) {
            this.activeColor = colors.accentFgAnsi();
            this.mutedColor = colors.mutedFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        // 上一页按钮
        if (currentPage > 1) {
            output.append(activeColor).append("<").append(RESET).append(" ");
        } else {
            output.append(mutedColor).append("<").append(RESET).append(" ");
        }

        // 页码按钮（显示前中后三部分）
        StringBuilder pages = new StringBuilder();
        for (int i = 1; i <= totalPages; i++) {
            if (i == 1 || i == totalPages || (i >= currentPage - 1 && i <= currentPage + 1)) {
                if (i == currentPage) {
                    pages.append(activeColor).append("[").append(i).append("]").append(RESET);
                } else {
                    pages.append(mutedColor).append("(").append(i).append(")").append(RESET);
                }
                pages.append(" ");
            } else if (i == currentPage - 2 || i == currentPage + 2) {
                pages.append(mutedColor).append("..").append(RESET).append(" ");
            }
        }

        output.append(pages);

        // 下一页按钮
        if (currentPage < totalPages) {
            output.append(activeColor).append(">").append(RESET);
        } else {
            output.append(mutedColor).append(">").append(RESET);
        }

        // 总数
        output.append("  ").append(mutedColor).append("(").append(totalItems).append(" items)").append(RESET);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT -> {
                if (currentPage > 1) currentPage--;
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT -> {
                if (currentPage < totalPages) currentPage++;
                yield true;
            }
            case 'h' -> {
                if (currentPage > 1) currentPage--;
                yield true;
            }
            case 'l' -> {
                if (currentPage < totalPages) currentPage++;
                yield true;
            }
            case 'g' -> {
                currentPage = 1;
                yield true;
            }
            case 'G' -> {
                currentPage = totalPages;
                yield true;
            }
            default -> false;
        };
    }
}
