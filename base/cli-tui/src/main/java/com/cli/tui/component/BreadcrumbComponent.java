package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 面包屑导航组件
 */
public class BreadcrumbComponent extends BaseComponent {

    private final List<String> items = new ArrayList<>();
    private int selectedIndex = 0;
    private ThemeColors themeColors;

    public BreadcrumbComponent() {
        super("Breadcrumb", 0, 1);
    }

    public BreadcrumbComponent addItem(String item) {
        items.add(item);
                markDirty();
        return this;
    }

    public BreadcrumbComponent setItems(List<String> items) {
        this.items.clear();
        this.items.addAll(items);
        return this;
    }

    public BreadcrumbComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String sep = " > ";
        String itemColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String accentColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 140, 66);

        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                output.append(mutedColor).append(sep).append(AnsiEscapes.RESET);
            }
            if (i == selectedIndex) {
                output.append(accentColor).append(AnsiEscapes.BOLD).append(items.get(i)).append(AnsiEscapes.RESET);
            } else {
                output.append(itemColor).append(items.get(i)).append(AnsiEscapes.RESET);
            }
        }
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                if (selectedIndex > 0) selectedIndex--; markDirty();yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                if (selectedIndex < items.size() - 1) selectedIndex++; markDirty();yield true;
            }
            default -> false;
        };
    }
}