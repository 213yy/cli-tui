package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 标签页组件 - 多面板切换
 */
public class TabsComponent extends BaseComponent {

    private final List<Tab> tabs = new ArrayList<>();
    private int selectedIndex = 0;
    private Consumer<Integer> onTabChange = null;
    private ThemeColors themeColors;
    private String borderColor = AnsiEscapes.fg256(255, 140, 66);

    public TabsComponent(int width, int height) {
        super("Tabs", width, height);
    }

    public TabsComponent addTab(String label) {
        tabs.add(new Tab(label, null));
                markDirty();
        return this;
    }

    public TabsComponent addTab(String label, Component content) {
        tabs.add(new Tab(label, content));
                markDirty();
        return this;
    }

    public TabsComponent onTabChange(Consumer<Integer> callback) {
        this.onTabChange = callback;
        return this;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        if (index >= 0 && index < tabs.size()) {
            selectedIndex = index;
            if (onTabChange != null) {
                onTabChange.accept(selectedIndex);
        markDirty();

            }
        }
    }

    public Tab getSelectedTab() {
        if (selectedIndex >= 0 && selectedIndex < tabs.size()) {
            return tabs.get(selectedIndex);
        }
        return null;
    }

    /** 设置主题颜色 */
    public TabsComponent theme(ThemeColors colors) {
        this.themeColors = colors;
        if (colors != null) {
            this.borderColor = colors.borderFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        // 渲染标签行
        renderTabBar();

        // 渲染内容区
        renderContent();

        return output.toString();
    }

    private void renderTabBar() {
        if (tabs.isEmpty()) return;

        int tabWidth = (width - 2) / tabs.size();
        int remainder = (width - 2) % tabs.size();

        for (int i = 0; i < tabs.size(); i++) {
            Tab tab = tabs.get(i);
            boolean isSelected = (i == selectedIndex);
            int actualWidth = tabWidth + (i < remainder ? 1 : 0);

            if (isSelected) {
                output.append(borderColor).append("|").append(RESET);
                output.append(themeColors != null ? themeColors.highlightBgAnsi() : "");
                output.append(themeColors != null ? themeColors.highlightFgAnsi() : "");
                output.append(" ").append(truncateToWidth(tab.label, actualWidth - 2)).append(" ");
                output.append(RESET);
            } else {
                output.append(borderColor).append("|").append(RESET);
                output.append(themeColors != null ? themeColors.mutedFgAnsi() : "");
                output.append(" ").append(truncateToWidth(tab.label, actualWidth - 2)).append(" ");
                output.append(RESET);
            }
        }
        output.append(borderColor).append("|").append(RESET);
        output.append("\n");
    }

    private void renderContent() {
        Tab selectedTab = getSelectedTab();
        if (selectedTab != null && selectedTab.content != null) {
            output.append(selectedTab.content.render());
        }
    }

    private String truncateToWidth(String s, int width) {
        if (s == null) return "";
        int displayWidth = AnsiUtils.displayWidth(s);
        if (displayWidth <= width) return s;
        return s.substring(0, Math.max(0, s.length() - 3)) + "...";
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT -> {
                if (selectedIndex > 0) {
                    selectedIndex--;
                    if (onTabChange != null) onTabChange.accept(selectedIndex);
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT -> {
                if (selectedIndex < tabs.size() - 1) {
                    selectedIndex++;
                    if (onTabChange != null) onTabChange.accept(selectedIndex);
                }
                yield true;
            }
            default -> false;
        };
    }

    public static class Tab {
        public final String label;
        public final Component content;

        public Tab(String label, Component content) {
            this.label = label;
            this.content = content;
        }
    }
}
