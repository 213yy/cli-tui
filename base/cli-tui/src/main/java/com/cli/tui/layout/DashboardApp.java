package com.cli.tui.layout;

import com.cli.tui.TuiApp;
import com.cli.tui.component.*;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.BorderStyle;
import com.cli.tui.theme.ThemeColors;

import java.util.List;

/**
 * Dashboard 型应用预置布局基类
 *
 * 自动提供：TitleBar + CategoryTabs + 左右分栏(ComponentList + MiniPreview) + StatusBar
 * 子类只需实现数据回调方法，无需关心布局计算、resize、主题/边框传播、Tab 切换
 *
 * 使用示例：
 * <pre>
 * public class MonitorApp extends DashboardApp {
 *     protected String getTitleText() { return "CLI Monitor"; }
 *     protected String[] getTabs() { return new String[]{"Overview","CPU","Memory"}; }
 *     protected int[] getTabCounts() { return new int[]{6,3,3}; }
 *     protected List<String> getLeftItems(int tab) { ... }
 *     protected String getRightDetail(int tab, int selected) { ... }
 * }
 * </pre>
 */
public abstract class DashboardApp extends TuiApp {

    // 布局组件
    protected TitleBar titleBar;
    protected CategoryTabs categoryTabs;
    protected ComponentList componentList;
    protected MiniPreview miniPreview;
    protected StatusBar statusBar;

    // 布局参数
    protected int leftRatio = 30; // 左侧列表占比百分比
    protected int listWidth;
    protected int previewWidth;
    protected int contentH;

    // ========== 子类必须实现的数据回调 ==========

    /** 应用标题 */
    protected abstract String getTitleText();

    /** Tab 标签名称数组 */
    protected abstract String[] getTabs();

    /** 每个 Tab 对应的计数（显示在 Tab 标签旁） */
    protected abstract int[] getTabCounts();

    /** 获取指定 Tab 下的左侧列表项 */
    protected abstract List<String> getLeftItems(int tabIndex);

    /** 获取指定 Tab + 选中项对应的右侧详情内容 */
    protected abstract String getRightDetail(int tabIndex, int selectedIndex);

    // ========== 子类可选覆盖的回调 ==========

    /** TitleBar 右侧信息（默认显示主题名 + 边框风格 + B=Border） */
    protected String getTitleRightInfo() {
        return currentTheme.name() + " | " + currentBorderStyle.abbreviation() + " | B=Border";
    }

    /** TitleBar 左侧信息 */
    protected String getTitleLeftInfo() {
        return "";
    }

    /** StatusBar 左侧文本 */
    protected String getStatusLeft() { return ""; }

    /** StatusBar 中间文本 */
    protected String getStatusCenter() { return ""; }

    /** StatusBar 右侧文本 */
    protected String getStatusRight() { return ""; }

    /** StatusBar 快捷键提示（默认自动生成） */
    protected String getStatusShortcuts() {
        return "← → Tab  ↑ ↓ Navigate  Enter:Detail  T:Theme  B:Border  q:Quit";
    }

    /** 选中项变化回调 */
    protected void onItemSelected(int tabIndex, int selectedIndex) {}

    /** 选中项激活（Enter）回调 */
    protected void onItemActivated(int tabIndex, int selectedIndex) {}

    /** Tab 切换回调 */
    protected void onTabChanged(int tabIndex) {}

    // ========== TuiApp 实现 ==========

    @Override
    protected void initLayout(int w, int h) {
        // 计算布局尺寸
        // TitleBar: 3行(上边框+标题+下边框), CategoryTabs: 4行(3行+换行)
        // 内容区上下边框: 2行, StatusBar: 1行
        contentH = Math.max(3, h - 10);
        listWidth = Math.max(12, w * leftRatio / 100);
        previewWidth = w - listWidth - 3; // 分隔符 + 右边距

        // 创建/更新组件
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

        miniPreview = new MiniPreview(Math.max(20, previewWidth), contentH);

        statusBar = new StatusBar(w);

        // 注册组件：自动传播主题和边框风格
        clearRegisteredComponents();
        registerComponent(titleBar);
        registerComponent(categoryTabs);
        registerComponent(componentList);
        registerComponent(miniPreview);
        registerComponent(statusBar);

        // 应用当前主题和边框风格
        for (var comp : registeredComponents) {
            comp.setTheme(colors);
            comp.setBorderStyle(currentBorderStyle);
        }

        // 加载初始 Tab 数据
        refreshCurrentTab();
    }

    @Override
    protected String render(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;
        String hStr = String.valueOf(borderChars.horizontal());

        // 更新 TitleBar 信息
        titleBar.setRightInfo(getTitleRightInfo());

        // ===== 第1-3行：TitleBar（带上下边框）=====
        String titleContent = titleBar.render();
        int titleDw = AnsiUtils.displayWidth(titleContent);
        sb.append(border).append(borderChars.topLeft()).append(hStr.repeat(w - 2)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(titleContent);
        if (titleDw < w - 2) sb.append(" ".repeat(w - 2 - titleDw));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.bottomLeft()).append(hStr.repeat(w - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        // ===== 第4-6行：CategoryTabs =====
        sb.append(categoryTabs.render()).append("\n");

        // ===== 内容区两栏 =====
        int listW = listWidth;
        int prevW = w - listW - 3;

        // 更新组件尺寸
        componentList.resize(listW, contentH + 2);
        miniPreview.resize(Math.max(20, prevW), contentH);

        // 内容区顶部边框
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(listW)).append(borderChars.tDown())
          .append(borderChars.hLine(prevW)).append(borderChars.topRight()).append(reset).append("\n");

        // ComponentList 自带边框，取中间内容行
        String[] leftLines = componentList.render().split("\n", -1);
        int leftContentStart = 1;
        int leftContentEnd = leftLines.length - 1;

        String[] rightLines = miniPreview.render().split("\n", -1);

        for (int i = 0; i < contentH; i++) {
            // 左栏
            sb.append(border).append(borderChars.vertical()).append(reset);
            int leftIdx = i + leftContentStart;
            if (leftIdx < leftContentEnd) {
                String rawLine = leftLines[leftIdx];
                String content = stripComponentListBorder(rawLine, listW);
                int cw = AnsiUtils.displayWidth(content);
                sb.append(content);
                if (cw < listW) sb.append(" ".repeat(listW - cw));
            } else {
                sb.append(" ".repeat(listW));
            }

            // 分隔符
            sb.append(border).append(borderChars.vertical()).append(reset);

            // 右栏
            if (i < rightLines.length) {
                String line = rightLines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > prevW) {
                    sb.append(AnsiUtils.truncateToWidth(line, prevW));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, prevW - lineW)));
                }
            } else {
                sb.append(" ".repeat(prevW));
            }

            // 右边框
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 内容区底部边框
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(listW)).append(borderChars.tUp())
          .append(borderChars.hLine(prevW)).append(borderChars.bottomRight()).append(reset).append("\n");

        // ===== StatusBar =====
        sb.append(renderStatusBar(w));

        return sb.toString();
    }

    /** 渲染 StatusBar */
    protected String renderStatusBar(int w) {
        statusBar.setLeftText(getStatusLeft());
        statusBar.setCenterText(getStatusCenter());
        statusBar.setRightText(getStatusRight());
        statusBar.clearShortcuts();
        String shortcuts = getStatusShortcuts();
        if (shortcuts != null && !shortcuts.isEmpty()) {
            // 解析快捷键文本为独立的 Shortcut 对象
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

    @Override
    protected boolean handleGlobalKey(int key) {
        // Tab 切换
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

        // 列表导航
        if (key == KeyResolver.KEY_UP || key == 'k' || key == KeyResolver.KEY_DOWN || key == 'j'
            || key == KeyResolver.KEY_PAGE_UP || key == KeyResolver.KEY_PAGE_DOWN) {
            componentList.handleKey(key);
            return true;
        }

        // Enter 激活
        if (key == '\n' || key == '\r') {
            onItemActivated(categoryTabs.getSelectedIndex(), componentList.getSelectedIndex());
            return true;
        }

        // 委托给父类处理默认全局快捷键（主题/边框/退出）
        return super.handleGlobalKey(key);
    }

    // ========== 辅助方法 ==========

    /** 刷新当前 Tab 的数据 */
    protected void refreshCurrentTab() {
        int tabIdx = categoryTabs.getSelectedIndex();
        List<String> items = getLeftItems(tabIdx);
        componentList.setItems(items);
        updatePreview();
    }

    /** 更新右侧预览 */
    protected void updatePreview() {
        int tabIdx = categoryTabs.getSelectedIndex();
        int selIdx = componentList.getSelectedIndex();
        String detail = getRightDetail(tabIdx, selIdx);
        List<String> items = getLeftItems(tabIdx);
        String selectedItem = selIdx < items.size() ? items.get(selIdx) : "";
        miniPreview.setContent(selectedItem, "", detail != null ? detail : "");
    }

    /** 去掉 ComponentList 自带边框，提取内容 */
    private String stripComponentListBorder(String line, int listW) {
        if (line.length() < 2) return line;
        // ComponentList 行格式：│color_seq content reset_seq │color_seq
        // 去掉第一个 │ 和最后一个 │ 及它们的颜色序列
        String stripped = line;
        // 去掉开头：borderColor + │ + RESET
        int firstVert = findFirstVerticalBar(stripped);
        if (firstVert >= 0) {
            // 跳过 │ 后面的 RESET 序列
            int contentStart = firstVert + 1;
            // 跳过 ANSI 序列
            while (contentStart < stripped.length() && stripped.charAt(contentStart) == '\033') {
                int endSeq = stripped.indexOf('m', contentStart);
                if (endSeq >= 0) contentStart = endSeq + 1;
                else break;
            }
            stripped = stripped.substring(contentStart);
        }
        // 去掉末尾的边框部分
        int lastVert = findLastVerticalBar(stripped);
        if (lastVert >= 0) {
            stripped = stripped.substring(0, lastVert);
        }
        // 清理末尾的 ANSI 序列
        stripped = stripped.stripTrailing();
        // 截断到 listW 宽度
        int dw = AnsiUtils.displayWidth(stripped);
        if (dw > listW) {
            return AnsiUtils.truncateToWidth(stripped, listW);
        }
        return stripped;
    }

    private int findFirstVerticalBar(String s) {
        char vert = borderChars.vertical();
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == vert) return i;
            if (s.charAt(i) == '\033') {
                int m = s.indexOf('m', i);
                if (m >= 0) i = m;
            }
        }
        return -1;
    }

    private int findLastVerticalBar(String s) {
        char vert = borderChars.vertical();
        for (int i = s.length() - 1; i >= 0; i--) {
            char c = s.charAt(i);
            if (c == vert) return i;
            if (c == 'm') {
                // 可能是 ANSI 序列结尾，跳过整个序列
                int escIdx = s.lastIndexOf('\033', i);
                if (escIdx >= 0 && escIdx < i) {
                    i = escIdx;
                }
            }
        }
        return -1;
    }

    // ========== 公共访问方法 ==========

    /** 获取当前 Tab 索引 */
    public int getCurrentTabIndex() {
        return categoryTabs != null ? categoryTabs.getSelectedIndex() : 0;
    }

    /** 设置当前 Tab 索引 */
    public void setCurrentTab(int index) {
        if (categoryTabs != null) {
            categoryTabs.setSelectedIndex(index);
            refreshCurrentTab();
        }
    }

    /** 获取当前选中项索引 */
    public int getSelectedIndex() {
        return componentList != null ? componentList.getSelectedIndex() : 0;
    }
}
