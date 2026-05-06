package com.cli.tui.layout;

import com.cli.tui.TuiApp;
import com.cli.tui.component.*;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.List;

/**
 * 编辑/管理型应用预置布局基类
 *
 * 自动提供：TitleBar + CategoryTabs + 左右分栏(ComponentList + DetailPanel) + 操作提示栏 + StatusBar
 * 侧重编辑/管理操作，左侧为列表，右侧为详情/编辑区
 *
 * 使用示例：
 * <pre>
 * public class GitApp extends EditorApp {
 *     protected String getTitleText() { return "CLI Git"; }
 *     protected String[] getTabs() { return new String[]{"Changes","Branches","Commits"}; }
 *     protected List<String> getLeftItems(int tab) { ... }
 *     protected String getRightDetail(int tab, int selected) { ... }
 *     protected String getActionHint() { return "Space:Stage  U:Unstage  D:Discard  C:Commit"; }
 * }
 * </pre>
 */
public abstract class EditorApp extends TuiApp {

    // 布局组件
    protected TitleBar titleBar;
    protected CategoryTabs categoryTabs;
    protected ComponentList componentList;
    protected MiniPreview detailPanel;
    protected StatusBar statusBar;

    // 布局参数
    protected int leftRatio = 30;
    protected int listWidth;
    protected int detailWidth;
    protected int contentH;

    // ========== 子类必须实现的数据回调 ==========

    /** 应用标题 */
    protected abstract String getTitleText();

    /** Tab 标签名称数组 */
    protected abstract String[] getTabs();

    /** 每个 Tab 对应的计数 */
    protected abstract int[] getTabCounts();

    /** 获取指定 Tab 下的左侧列表项 */
    protected abstract List<String> getLeftItems(int tabIndex);

    /** 获取指定 Tab + 选中项对应的右侧详情内容 */
    protected abstract String getRightDetail(int tabIndex, int selectedIndex);

    // ========== 子类可选覆盖 ==========

    protected String getTitleRightInfo() {
        return currentTheme.name() + " | " + currentBorderStyle.abbreviation() + " | B=Border";
    }

    protected String getTitleLeftInfo() { return ""; }

    /** 操作提示文本（显示在内容区和 StatusBar 之间） */
    protected String getActionHint() { return ""; }

    /** StatusBar 快捷键提示 */
    protected String getStatusShortcuts() {
        return "← → Tab  ↑ ↓ Navigate  Enter:Detail  T:Theme  B:Border  q:Quit";
    }

    protected String getStatusLeft() { return ""; }
    protected String getStatusCenter() { return ""; }
    protected String getStatusRight() { return ""; }

    protected void onItemSelected(int tabIndex, int selectedIndex) {}
    protected void onItemActivated(int tabIndex, int selectedIndex) {}
    protected void onTabChanged(int tabIndex) {}

    // ========== TuiApp 实现 ==========

    @Override
    protected void initLayout(int w, int h) {
        // TitleBar: 3行, CategoryTabs: 4行, 操作提示: 1行(如有), StatusBar: 1行
        int actionHintH = getActionHint().isEmpty() ? 0 : 1;
        contentH = Math.max(3, h - 9 - actionHintH);
        listWidth = Math.max(12, w * leftRatio / 100);
        detailWidth = w - listWidth - 3;

        titleBar = new TitleBar(" " + getTitleText() + " ", w);
        titleBar.setLeftInfo(getTitleLeftInfo());
        titleBar.setRightInfo(getTitleRightInfo());

        categoryTabs = new CategoryTabs(w);
        String[] tabs = getTabs();
        int[] counts = getTabCounts();
        for (int i = 0; i < tabs.length; i++) {
            categoryTabs.addTab(tabs[i], i < counts.length ? counts[i] : 0);
        }

        componentList = new ComponentList(listWidth, contentH + 2);
        componentList.onSelect(idx -> {
            onItemSelected(categoryTabs.getSelectedIndex(), idx);
        });

        detailPanel = new MiniPreview(Math.max(20, detailWidth), contentH);

        statusBar = new StatusBar(w);

        // 注册组件
        clearRegisteredComponents();
        registerComponent(titleBar);
        registerComponent(categoryTabs);
        registerComponent(componentList);
        registerComponent(detailPanel);
        registerComponent(statusBar);
        for (var comp : registeredComponents) {
            comp.setTheme(colors);
            comp.setBorderStyle(currentBorderStyle);
        }

        refreshCurrentTab();
    }

    @Override
    protected String render(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;
        String hStr = String.valueOf(borderChars.horizontal());

        titleBar.setRightInfo(getTitleRightInfo());

        // TitleBar
        String titleContent = titleBar.render();
        int titleDw = AnsiUtils.displayWidth(titleContent);
        sb.append(border).append(borderChars.topLeft()).append(hStr.repeat(w - 2)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(titleContent);
        if (titleDw < w - 2) sb.append(" ".repeat(w - 2 - titleDw));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.bottomLeft()).append(hStr.repeat(w - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        // CategoryTabs
        sb.append(categoryTabs.render()).append("\n");

        // 内容区
        int listW = listWidth;
        int detW = w - listW - 3;
        componentList.resize(listW, contentH + 2);
        detailPanel.resize(Math.max(20, detW), contentH);

        // 顶部边框
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(listW)).append(borderChars.tDown())
          .append(borderChars.hLine(detW)).append(borderChars.topRight()).append(reset).append("\n");

        String[] leftLines = componentList.render().split("\n", -1);
        int leftStart = 1, leftEnd = leftLines.length - 1;
        String[] rightLines = detailPanel.render().split("\n", -1);

        for (int i = 0; i < contentH; i++) {
            sb.append(border).append(borderChars.vertical()).append(reset);
            int leftIdx = i + leftStart;
            if (leftIdx < leftEnd) {
                String rawLine = leftLines[leftIdx];
                String content = stripBorder(rawLine, listW);
                int cw = AnsiUtils.displayWidth(content);
                sb.append(content);
                if (cw < listW) sb.append(" ".repeat(listW - cw));
            } else {
                sb.append(" ".repeat(listW));
            }
            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < rightLines.length) {
                String line = rightLines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > detW) {
                    sb.append(AnsiUtils.truncateToWidth(line, detW));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, detW - lineW)));
                }
            } else {
                sb.append(" ".repeat(detW));
            }
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底部边框
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(listW)).append(borderChars.tUp())
          .append(borderChars.hLine(detW)).append(borderChars.bottomRight()).append(reset).append("\n");

        // 操作提示
        String hint = getActionHint();
        if (!hint.isEmpty()) {
            sb.append(colors.mutedFgAnsi()).append(AnsiUtils.centerText(hint, w)).append(reset).append("\n");
        }

        // StatusBar
        sb.append(renderStatusBar(w));

        return sb.toString();
    }

    @Override
    protected boolean handleGlobalKey(int key) {
        if (key == KeyResolver.KEY_LEFT || key == 'h') {
            if (categoryTabs.getSelectedIndex() > 0) {
                categoryTabs.handleKey(key);
                refreshCurrentTab();
                onTabChanged(categoryTabs.getSelectedIndex());
            }
            return true;
        }
        if (key == KeyResolver.KEY_RIGHT || key == 'l') {
            if (categoryTabs.getSelectedIndex() < categoryTabs.tabCount() - 1) {
                categoryTabs.handleKey(key);
                refreshCurrentTab();
                onTabChanged(categoryTabs.getSelectedIndex());
            }
            return true;
        }
        if (key == KeyResolver.KEY_UP || key == 'k' || key == KeyResolver.KEY_DOWN || key == 'j'
            || key == KeyResolver.KEY_PAGE_UP || key == KeyResolver.KEY_PAGE_DOWN) {
            componentList.handleKey(key);
            return true;
        }
        if (key == '\n' || key == '\r') {
            onItemActivated(categoryTabs.getSelectedIndex(), componentList.getSelectedIndex());
            return true;
        }
        // 委托给父类处理默认全局快捷键（主题/边框/退出）
        return super.handleGlobalKey(key);
    }

    // ========== 辅助 ==========

    protected void refreshCurrentTab() {
        int tabIdx = categoryTabs.getSelectedIndex();
        componentList.setItems(getLeftItems(tabIdx));
        updatePreview();
    }

    protected void updatePreview() {
        int tabIdx = categoryTabs.getSelectedIndex();
        int selIdx = componentList.getSelectedIndex();
        List<String> items = getLeftItems(tabIdx);
        String title = selIdx < items.size() ? items.get(selIdx) : "";
        String detail = getRightDetail(tabIdx, selIdx);
        detailPanel.setContent(title, "", detail != null ? detail : "");
    }

    protected String renderStatusBar(int w) {
        statusBar.setLeftText(getStatusLeft());
        statusBar.setCenterText(getStatusCenter());
        statusBar.setRightText(getStatusRight());
        // 快捷键提示
        String shortcuts = getStatusShortcuts();
        if (shortcuts != null && !shortcuts.isEmpty()) {
            statusBar.clearShortcuts();
            String[] parts = shortcuts.split("  ");
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    int colonIdx = trimmed.indexOf(':');
                    if (colonIdx > 0) {
                        statusBar.addShortcut(trimmed.substring(0, colonIdx), trimmed.substring(colonIdx + 1));
                    } else {
                        int spaceIdx = trimmed.indexOf(' ');
                        if (spaceIdx > 0) {
                            statusBar.addShortcut(trimmed.substring(0, spaceIdx), trimmed.substring(spaceIdx + 1));
                        } else {
                            statusBar.addShortcut(trimmed, "");
                        }
                    }
                }
            }
        }
        return statusBar.render();
    }

    private String stripBorder(String line, int listW) {
        String stripped = line;
        char vert = borderChars.vertical();
        int firstVert = -1;
        for (int i = 0; i < stripped.length(); i++) {
            char c = stripped.charAt(i);
            if (c == vert) { firstVert = i; break; }
            if (c == '\033') { int m = stripped.indexOf('m', i); if (m >= 0) i = m; }
        }
        if (firstVert >= 0) {
            int start = firstVert + 1;
            while (start < stripped.length() && stripped.charAt(start) == '\033') {
                int m = stripped.indexOf('m', start);
                if (m >= 0) start = m + 1; else break;
            }
            stripped = stripped.substring(start);
        }
        int lastVert = -1;
        for (int i = stripped.length() - 1; i >= 0; i--) {
            char c = stripped.charAt(i);
            if (c == vert) { lastVert = i; break; }
        }
        if (lastVert >= 0) stripped = stripped.substring(0, lastVert);
        stripped = stripped.stripTrailing();
        int dw = AnsiUtils.displayWidth(stripped);
        return dw > listW ? AnsiUtils.truncateToWidth(stripped, listW) : stripped;
    }

    public int getCurrentTabIndex() { return categoryTabs != null ? categoryTabs.getSelectedIndex() : 0; }
    public void setCurrentTab(int index) { if (categoryTabs != null) { categoryTabs.setSelectedIndex(index); refreshCurrentTab(); } }
    public int getSelectedIndex() { return componentList != null ? componentList.getSelectedIndex() : 0; }
}
