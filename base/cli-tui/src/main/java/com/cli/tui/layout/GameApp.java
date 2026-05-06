package com.cli.tui.layout;

import com.cli.tui.TuiApp;
import com.cli.tui.component.*;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.List;

/**
 * 游戏型应用预置布局基类
 *
 * 默认状态：TitleBar + CategoryTabs + 左侧信息面板 + 右侧游戏区域 + StatusBar
 * 全屏状态（按 F 切换）：隐藏除游戏区域外的所有 UI，游戏区最大化
 *
 * 子类需要实现游戏渲染和逻辑：
 * <pre>
 * public class SnakeApp extends GameApp {
 *     protected String getTitleText() { return "CLI Snake"; }
 *     protected String getTitleInfo() { return "Score: " + score + " Best: " + best; }
 *     protected String renderGameArea(int w, int h) { ... }
 *     protected void onGameTick() { ... }  // 游戏逻辑更新
 *     protected boolean onGameKey(int key) { ... }  // 游戏按键处理
 * }
 * </pre>
 */
public abstract class GameApp extends TuiApp {

    // 布局组件
    protected TitleBar titleBar;
    protected CategoryTabs categoryTabs;
    protected ComponentList infoPanel;
    protected StatusBar statusBar;

    // 全屏模式
    protected boolean fullscreen = false;

    // 布局参数
    protected int leftRatio = 25;
    protected int infoWidth;
    protected int gameWidth;
    protected int contentH;

    // ========== 子类必须实现 ==========

    /** 应用标题 */
    protected abstract String getTitleText();

    /** Tab 标签名称数组（如游戏模式） */
    protected abstract String[] getTabs();

    /** Tab 计数 */
    protected abstract int[] getTabCounts();

    /** 左侧信息面板数据（操作说明、高分榜等） */
    protected abstract List<String> getInfoItems(int tabIndex);

    /** 渲染游戏区域内容 */
    protected abstract String renderGameArea(int width, int height);

    // ========== 子类可选覆盖 ==========

    /** TitleBar 右侧信息（如分数、关卡） */
    protected String getTitleInfo() { return ""; }

    protected String getTitleRightInfo() {
        String info = getTitleInfo();
        String base = currentTheme.name() + " | B=Border";
        return info.isEmpty() ? base : info + " | " + base;
    }

    /** StatusBar 快捷键提示 */
    protected String getStatusShortcuts() {
        return "F:FullScreen  ← ↑ ↓ → Play  P:Pause  R:Restart  T:Theme  B:Border  q:Quit";
    }

    /** 游戏按键处理（全屏和窗口模式都生效） */
    protected boolean onGameKey(int key) { return false; }

    /** 游戏 tick（每帧调用） */
    protected void onGameTick() {}

    /** Tab 切换回调 */
    protected void onTabChanged(int tabIndex) {}

    // ========== TuiApp 实现 ==========

    @Override
    protected void initLayout(int w, int h) {
        contentH = Math.max(3, h - 10);
        infoWidth = Math.max(12, w * leftRatio / 100);
        gameWidth = w - infoWidth - 3;

        titleBar = new TitleBar(" " + getTitleText() + " ", w);
        titleBar.setRightInfo(getTitleRightInfo());

        categoryTabs = new CategoryTabs(w);
        String[] tabs = getTabs();
        int[] counts = getTabCounts();
        for (int i = 0; i < tabs.length; i++) {
            categoryTabs.addTab(tabs[i], i < counts.length ? counts[i] : 0);
        }

        infoPanel = new ComponentList(infoWidth, contentH + 2);
        statusBar = new StatusBar(w);

        clearRegisteredComponents();
        registerComponent(titleBar);
        registerComponent(categoryTabs);
        registerComponent(infoPanel);
        registerComponent(statusBar);
        for (var comp : registeredComponents) {
            comp.setTheme(colors);
            comp.setBorderStyle(currentBorderStyle);
        }

        refreshInfoPanel();
    }

    @Override
    protected String render(int w, int h) {
        // 全屏模式：仅游戏区域 + 一行底部信息
        if (fullscreen) {
            return renderFullscreen(w, h);
        }
        return renderWindowed(w, h);
    }

    /** 窗口模式渲染 */
    protected String renderWindowed(int w, int h) {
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
        int infoW = infoWidth;
        int gameW = w - infoW - 3;
        infoPanel.resize(infoW, contentH + 2);

        // 顶部边框
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(infoW)).append(borderChars.tDown())
          .append(borderChars.hLine(gameW)).append(borderChars.topRight()).append(reset).append("\n");

        // 左侧信息面板
        String[] infoLines = infoPanel.render().split("\n", -1);
        int infoStart = 1, infoEnd = infoLines.length - 1;

        // 右侧游戏区域
        String gameContent = renderGameArea(gameW, contentH);
        String[] gameLines = gameContent.split("\n", -1);

        for (int i = 0; i < contentH; i++) {
            // 左栏
            sb.append(border).append(borderChars.vertical()).append(reset);
            int infoIdx = i + infoStart;
            if (infoIdx < infoEnd) {
                String rawLine = infoLines[infoIdx];
                String content = stripBorder(rawLine, infoW);
                int cw = AnsiUtils.displayWidth(content);
                sb.append(content);
                if (cw < infoW) sb.append(" ".repeat(infoW - cw));
            } else {
                sb.append(" ".repeat(infoW));
            }

            // 分隔符
            sb.append(border).append(borderChars.vertical()).append(reset);

            // 右栏（游戏区域）
            if (i < gameLines.length) {
                String line = gameLines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > gameW) {
                    sb.append(AnsiUtils.truncateToWidth(line, gameW));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, gameW - lineW)));
                }
            } else {
                sb.append(" ".repeat(gameW));
            }

            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底部边框
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(infoW)).append(borderChars.tUp())
          .append(borderChars.hLine(gameW)).append(borderChars.bottomRight()).append(reset).append("\n");

        // StatusBar
        sb.append(renderStatusBar(w));

        return sb.toString();
    }

    /** 全屏模式渲染：游戏区域最大化 + 一行底部信息 */
    protected String renderFullscreen(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        // 游戏区域占满整个终端（除底部1行信息条）
        int gameH = h - 1;
        int gameW = w - 2; // 左右边框

        // 游戏区域外框
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(gameW)).append(borderChars.topRight()).append(reset).append("\n");

        String gameContent = renderGameArea(gameW, gameH - 2);
        String[] gameLines = gameContent.split("\n", -1);

        for (int i = 0; i < gameH - 2; i++) {
            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < gameLines.length) {
                String line = gameLines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > gameW) {
                    sb.append(AnsiUtils.truncateToWidth(line, gameW));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, gameW - lineW)));
                }
            } else {
                sb.append(" ".repeat(gameW));
            }
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(gameW)).append(borderChars.bottomRight()).append(reset).append("\n");

        // 底部信息条
        String info = getTitleInfo() + "  |  F:Window  P:Pause  R:Restart  q:Quit";
        sb.append(colors.mutedFgAnsi()).append(AnsiUtils.centerText(info, w)).append(reset);

        return sb.toString();
    }

    @Override
    protected boolean handleGlobalKey(int key) {
        // F 键切换全屏
        if (key == 'f' || key == 'F') {
            fullscreen = !fullscreen;
            return true;
        }

        // 游戏按键优先处理
        if (onGameKey(key)) return true;

        if (!fullscreen) {
            // 窗口模式：Tab 切换
            if (key == KeyResolver.KEY_LEFT || key == 'h') {
                if (categoryTabs.getSelectedIndex() > 0) {
                    categoryTabs.handleKey(key);
                    refreshInfoPanel();
                    onTabChanged(categoryTabs.getSelectedIndex());
                }
                return true;
            }
            if (key == KeyResolver.KEY_RIGHT || key == 'l') {
                if (categoryTabs.getSelectedIndex() < categoryTabs.tabCount() - 1) {
                    categoryTabs.handleKey(key);
                    refreshInfoPanel();
                    onTabChanged(categoryTabs.getSelectedIndex());
                }
                return true;
            }
        }

        // 委托给父类处理默认全局快捷键（主题/边框/退出）
        return super.handleGlobalKey(key);
    }

    @Override
    protected void onAnimationTick() {
        onGameTick();
    }

    // ========== 辅助 ==========

    protected void refreshInfoPanel() {
        int tabIdx = categoryTabs.getSelectedIndex();
        infoPanel.setItems(getInfoItems(tabIdx));
    }

    protected String renderStatusBar(int w) {
        statusBar.setLeftText(getTitleInfo());
        statusBar.setRightText("[" + currentBorderStyle.abbreviation() + "]");
        return statusBar.render();
    }

    private String stripBorder(String line, int width) {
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
        return dw > width ? AnsiUtils.truncateToWidth(stripped, width) : stripped;
    }

    // ========== 公共方法 ==========

    public boolean isFullscreen() { return fullscreen; }
    public void setFullscreen(boolean fs) { this.fullscreen = fs; }
    public int getCurrentTabIndex() { return categoryTabs != null ? categoryTabs.getSelectedIndex() : 0; }
}
