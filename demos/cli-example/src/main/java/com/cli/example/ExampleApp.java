package com.cli.example;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.BorderChars;
import com.cli.tui.theme.BorderStyle;
import com.cli.tui.theme.Theme;
import com.cli.tui.theme.ThemeColors;
import com.cli.tui.component.Feature;
import com.cli.example.feature.FeatureRegistry;
import com.cli.example.feature.ProgressFeature;
import com.cli.example.feature.SpinnerFeature;
import com.cli.example.feature.ClockFeature;
import com.cli.example.feature.ProgressRingFeature;
import com.cli.example.feature.MarqueeFeature;
import com.cli.example.feature.TimerFeature;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.NonBlockingReader;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CLI Example - TUI组件展示应用
 * 简洁设计：左侧列表 + 右侧预览（无嵌套边框）
 */
public class ExampleApp {

    private final Terminal terminal;
    private final NonBlockingReader reader;

    private Theme currentTheme = Theme.DEFAULT;
    private ThemeColors colors;
    private BorderChars borderChars = BorderChars.of(BorderStyle.ASCII);
    private BorderStyle currentBorderStyle = BorderStyle.ASCII;

    private static final int TITLE_HEIGHT = 4;  // 顶边框 + 标题 + 状态 + 底边框
    private static final int STATUS_HEIGHT = 1;

    private final String[] featureNames = FeatureRegistry.names();
    private final String[] featureDescs = FeatureRegistry.descriptions();

    private int selectedFeature = 0;
    private int scrollOffset = 0;
    private int currentHeight = 24;
    private boolean running = true;
    private boolean listMode = true;

    private long lastAnimTime = 0;
    private static final long ANIM_INTERVAL_MS = 500;  // 减少抖动

    private final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public ExampleApp(Terminal terminal, NonBlockingReader reader) {
        this.terminal = terminal;
        this.reader = reader;
        this.colors = currentTheme.colors();
    }

    public void run() throws IOException {
        terminal.enterRawMode();
        try { terminal.echo(false); } catch (Exception ignored) {}

        System.out.print(AnsiEscapes.CLEAR_SCREEN);
        System.out.print(AnsiEscapes.HIDE_CURSOR);
        System.out.flush();

        // 强制首帧渲染，避免黑屏
        int initWidth = Math.max(80, terminal.getWidth());
        int initHeight = Math.max(24, terminal.getHeight());
        render(initWidth, initHeight);
        try { Thread.sleep(100); } catch (InterruptedException ignored) {} // 给终端时间显示

        try {
            while (running) {
                int width = Math.max(80, terminal.getWidth());
                int height = Math.max(24, terminal.getHeight());

                if (reader.available() > 0) {
                    int key = reader.read();
                    if (key == -1) { running = false; break; }
                    handleKey(key);
                    render(width, height);
                } else {
                    long now = System.currentTimeMillis();
                    if (now - lastAnimTime >= ANIM_INTERVAL_MS) {
                        lastAnimTime = now;
                        if (hasAnimatableFeature()) {
                            updateAnimations();
                            render(width, height);
                        }
                    }
                    Thread.sleep(20);
                }
            }
        } catch (InterruptedException e) {
            // ignore
        } finally {
            System.out.print("\033[0m\033[?25h\033[2J");
            System.out.flush();
        }
    }

    private boolean hasAnimatableFeature() {
        Feature feat = FeatureRegistry.get(selectedFeature);
        return feat instanceof ProgressFeature || feat instanceof SpinnerFeature
            || feat instanceof ClockFeature || feat instanceof ProgressRingFeature
            || feat instanceof MarqueeFeature || feat instanceof TimerFeature;
    }

    private void updateAnimations() {
        Feature feat = FeatureRegistry.get(selectedFeature);
        if (feat instanceof ProgressFeature pf) pf.tick();
        else if (feat instanceof SpinnerFeature sf) sf.tick();
        else if (feat instanceof ClockFeature cf) cf.tick();
        else if (feat instanceof ProgressRingFeature prf) prf.tick();
        else if (feat instanceof MarqueeFeature mf) mf.tick();
        else if (feat instanceof TimerFeature tf) tf.tick();
    }

    private void render(int width, int height) {
        StringBuilder sb = new StringBuilder();
        sb.append(AnsiEscapes.HIDE_CURSOR);
        sb.append(AnsiEscapes.moveTo(1, 1));

        if (listMode) {
            renderListMode(sb, width, height);
        } else {
            renderOperateMode(sb, width, height);
        }

        System.out.print(sb.toString());
        System.out.flush();
    }

    private void renderListMode(StringBuilder sb, int width, int height) {
        currentHeight = height;
        // 左侧面板: |(1) + 选择符(1) + 名称(10) + |(1) + 描述(25) + 滚动条(1) + |(1) = 40
        // 右侧面板: 内容 + |(1)
        int leftPanelW = 40;
        int rightPanelW = width - leftPanelW;
        int contentH = height - TITLE_HEIGHT - STATUS_HEIGHT;

        renderTitleBar(sb, width);
        renderListContent(sb, leftPanelW, rightPanelW, contentH);
        renderStatusBar(sb, width);
    }

    private void renderOperateMode(StringBuilder sb, int width, int height) {
        currentHeight = height;
        renderOperateTitleBar(sb, width);

        Feature feat = FeatureRegistry.get(selectedFeature);
        String border = colors.borderFgAnsi();
        String dimBorder = colors.mutedFgAnsi();
        String reset = AnsiEscapes.RESET;
        int contentH = height - TITLE_HEIGHT - STATUS_HEIGHT - 2;

        // 左侧功能列表侧边栏宽度
        int sidebarW = 20;
        // 右侧内容区宽度 = 总宽度 - 左侧边框1 - sidebarW - 分隔线1 - 右侧边框1
        int rightContentW = width - sidebarW - 3;

        // 获取右侧内容
        String content = feat.render(rightContentW, contentH, colors);
        String[] rightLines = content.split("\n", -1);

        // 左侧滚动条信息
        boolean hasScrollBar = featureNames.length > contentH;
        int scrollable = Math.max(1, featureNames.length - contentH);
        int scrollBarPos = hasScrollBar ? (scrollOffset * (contentH - 1)) / scrollable : 0;
        scrollBarPos = Math.min(scrollBarPos, contentH - 1);

        // 顶部分隔线（sidebar + 分隔 + 右侧）
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(sidebarW)).append(borderChars.tDown()).append(borderChars.hLine(rightContentW)).append(borderChars.topRight()).append(reset).append("\n");

        // 逐行渲染
        for (int i = 0; i < contentH; i++) {
            // 左侧功能列表
            int itemIndex = scrollOffset + i;
            sb.append(border).append(borderChars.vertical()).append(reset);

            if (itemIndex < featureNames.length) {
                boolean isSelected = (itemIndex == selectedFeature);
                if (isSelected) sb.append(colors.highlightBgAnsi());
                sb.append(isSelected ? ">" : " ");
                sb.append(isSelected ? colors.highlightFgBoldAnsi() : colors.fgAnsi());

                // 名称截断到 sidebarW - 3（选择符1 + 名称 + 滚动条1）
                int nameMaxW = sidebarW - 3;
                String displayName = AnsiUtils.truncateToWidth(featureNames[itemIndex], nameMaxW);
                sb.append(displayName);
                sb.append(" ".repeat(Math.max(0, nameMaxW - AnsiUtils.displayWidth(displayName))));

                sb.append(reset);
            } else {
                sb.append(" ".repeat(sidebarW - 1));
            }

            // 滚动条
            if (hasScrollBar) {
                if (i == scrollBarPos) {
                    sb.append(colors.accentFgAnsi()).append("█").append(reset);
                } else {
                    sb.append(dimBorder).append("│").append(reset);
                }
            } else {
                sb.append(" ");
            }

            // 分隔线
            sb.append(border).append(borderChars.vertical()).append(reset);

            // 右侧内容
            if (i < rightLines.length) {
                String line = rightLines[i];
                int lineDw = AnsiUtils.displayWidth(line);
                if (lineDw > rightContentW) {
                    sb.append(AnsiUtils.truncateToWidth(line, rightContentW));
                } else {
                    sb.append(line);
                    if (lineDw < rightContentW) sb.append(" ".repeat(rightContentW - lineDw));
                }
            } else {
                sb.append(" ".repeat(rightContentW));
            }

            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < contentH - 1) sb.append("\n");
        }

        // 底部分隔线
        sb.append("\n").append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(sidebarW)).append(borderChars.tUp()).append(borderChars.hLine(rightContentW)).append(borderChars.bottomRight()).append(reset);
        sb.append("\n");
        renderOperateStatusBar(sb, width);
    }

    private void renderTitleBar(StringBuilder sb, int width) {
        String title = " CLI TUI Component Gallery ";
        String timeStr = LocalDateTime.now().format(TIME_FMT);
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        // 顶边框
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(width - 2)).append(borderChars.topRight()).append(reset).append("\n");

        // 标题行
        int titleDw = AnsiUtils.displayWidth(title);
        String rightInfo = timeStr + " B=Border";
        int rightDw = AnsiUtils.displayWidth(rightInfo);
        int available = width - 2 - titleDw - rightDw - 3;
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD).append(title).append(reset);
        sb.append(" ".repeat(Math.max(0, available)));
        sb.append(colors.mutedFgAnsi()).append(rightInfo).append(reset);
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");

        // 状态行
        String statusLeft = (selectedFeature + 1) + "/" + featureNames.length + " - " + featureNames[selectedFeature];
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(colors.goodFgAnsi()).append("*").append(reset).append(" Running ");
        sb.append(colors.mutedFgAnsi()).append("|").append(reset).append(" ");
        sb.append(colors.fgAnsi()).append(statusLeft).append(reset);
        int usedDw = AnsiUtils.displayWidth("* Running | " + statusLeft);
        int padding = width - 2 - usedDw;
        sb.append(" ".repeat(Math.max(0, padding)));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");

        // 底边框
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(width - 2)).append(borderChars.bottomRight()).append(reset).append("\n");
    }

    private void renderOperateTitleBar(StringBuilder sb, int width) {
        String title = " " + featureNames[selectedFeature] + " - " + featureDescs[selectedFeature] + " ";
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(width - 2)).append(borderChars.topRight()).append(reset).append("\n");

        String rightInfo = "B=Border";
        int titleDw = AnsiUtils.displayWidth(title);
        int rightDw = rightInfo.length();
        int pad = Math.max(0, width - 2 - titleDw - rightDw);
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD).append(title).append(reset);
        sb.append(" ".repeat(pad));
        sb.append(colors.mutedFgAnsi()).append(rightInfo).append(reset);
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");

        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(width - 2)).append(borderChars.bottomRight()).append(reset).append("\n");
    }

    /**
     * 渲染列表内容区域
     * 左侧：功能列表（名称 + 描述 + 滚动条）
     * 右侧：组件预览（无边框）
     */
    private void renderListContent(StringBuilder sb, int leftPanelW, int rightPanelW, int height) {
        String border = colors.borderFgAnsi();
        String dimBorder = colors.mutedFgAnsi();
        String reset = AnsiEscapes.RESET;

		// 获取右侧内容（减去右边框宽度）
        Feature feat = FeatureRegistry.get(selectedFeature);
        String rightContent = feat.render(rightPanelW - 1, height, colors);
        String[] rightLines = rightContent.split("\n", -1);

        // 滚动条信息
        boolean hasScrollBar = featureNames.length > height;
        int scrollable = Math.max(1, featureNames.length - height);
        int scrollBarPos = hasScrollBar ? (scrollOffset * (height - 1)) / scrollable : 0;
        scrollBarPos = Math.min(scrollBarPos, height - 1);

        // 右侧内容宽度（不含右边框）
        int rightContentW = rightPanelW - 1;

        // 逐行渲染
        for (int i = 0; i < height; i++) {
            // ========== 左侧面板 ==========
            sb.append(border).append(borderChars.vertical()).append(reset);

            int itemIndex = scrollOffset + i;
            if (itemIndex < featureNames.length) {
                boolean isSelected = (itemIndex == selectedFeature);
                String name = featureNames[itemIndex];
                String desc = featureDescs[itemIndex];

                if (isSelected) sb.append(colors.highlightBgAnsi());
                sb.append(isSelected ? ">" : " ");
                sb.append(isSelected ? colors.highlightFgBoldAnsi() : colors.fgAnsi());

                // 名称：10个显示宽度
                String displayName = AnsiUtils.truncateToWidth(name, 10);
                sb.append(displayName);
                sb.append(" ".repeat(10 - AnsiUtils.displayWidth(displayName)));

                sb.append(colors.mutedFgAnsi()).append("|").append(reset);

                // 描述：25个显示宽度
                String displayDesc = AnsiUtils.truncateToWidth(desc, 25);
                sb.append(isSelected ? colors.highlightFgAnsi() : colors.mutedFgAnsi());
                sb.append(displayDesc);
                sb.append(" ".repeat(25 - AnsiUtils.displayWidth(displayDesc)));

                sb.append(reset);
            } else {
                sb.append(" ".repeat(10)).append(colors.mutedFgAnsi()).append("|").append(reset);
                sb.append(" ".repeat(25));
            }

            // 滚动条（带虚线背景）
            if (hasScrollBar) {
                if (i == scrollBarPos) {
                    sb.append(colors.accentFgAnsi()).append("█").append(reset);
                } else {
                    sb.append(dimBorder).append("│").append(reset);
                }
            } else {
                sb.append(" ");
            }

            sb.append(border).append(borderChars.vertical()).append(reset);

            // ========== 右侧面板（带边框）==========
            if (i < rightLines.length) {
                String line = rightLines[i];
                int lineDw = AnsiUtils.displayWidth(line);
                if (lineDw > rightContentW) {
                    sb.append(AnsiUtils.truncateToWidth(line, rightContentW));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(rightContentW - lineDw));
                }
            } else {
                sb.append(" ".repeat(rightContentW));
            }

            sb.append(border).append(borderChars.vertical()).append(reset);

            if (i < height - 1) sb.append("\n");
        }
    }

    private void renderStatusBar(StringBuilder sb, int width) {
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(colors.statusBgAnsi()).append(colors.statusFgAnsi());

        StringBuilder text = new StringBuilder();
        text.append("[").append(currentBorderStyle.abbreviation()).append("] ");
        text.append(AnsiEscapes.BOLD).append("j/k").append(reset)
            .append(colors.statusBgAnsi()).append(colors.statusFgAnsi()).append(" Move ");
        text.append(AnsiEscapes.BOLD).append("PgUp/Dn").append(reset)
            .append(colors.statusBgAnsi()).append(colors.statusFgAnsi()).append(" Page ");
        text.append(AnsiEscapes.BOLD).append("T").append(reset)
            .append(colors.statusBgAnsi()).append(colors.statusFgAnsi()).append(" Theme ");
        text.append(AnsiEscapes.BOLD).append("Q").append(reset)
            .append(colors.statusBgAnsi()).append(colors.statusFgAnsi()).append(" Quit");

        String content = text.toString();
        int contentW = AnsiUtils.displayWidth(content);
        if (contentW < width - 2) {
            sb.append(content).append(" ".repeat(width - 2 - contentW));
        } else {
            sb.append(AnsiUtils.truncateToWidth(content, width - 2));
        }
        sb.append(colors.statusBgAnsi()).append(colors.statusFgAnsi());
        sb.append(AnsiEscapes.RESET);
        sb.append(border).append(borderChars.vertical()).append(reset).append(AnsiEscapes.RESET);
    }

    private void renderOperateStatusBar(StringBuilder sb, int width) {
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(colors.statusBgAnsi()).append(colors.statusFgAnsi());

        StringBuilder text = new StringBuilder();
        text.append("[").append(currentBorderStyle.abbreviation()).append("] ");
        text.append(AnsiEscapes.BOLD).append("ESC").append(reset)
            .append(colors.statusBgAnsi()).append(colors.statusFgAnsi()).append(" Back ");
        text.append(AnsiEscapes.BOLD).append("ESC").append(reset)
            .append(colors.statusBgAnsi()).append(colors.statusFgAnsi())
            .append(sidebarFocused ? " Back " : " Nav ");

        Feature feat = FeatureRegistry.get(selectedFeature);
        String hint = feat.getKeyHint();
        if (hint != null && !hint.isEmpty()) {
            text.append(AnsiEscapes.BOLD).append(hint).append(reset);
        }

        String content = text.toString();
        int contentW = AnsiUtils.displayWidth(content);
        if (contentW < width - 2) {
            sb.append(content).append(" ".repeat(width - 2 - contentW));
        } else {
            sb.append(AnsiUtils.truncateToWidth(content, width - 2));
        }
        sb.append(colors.statusBgAnsi()).append(colors.statusFgAnsi());
        sb.append(border).append(borderChars.vertical()).append(reset).append(AnsiEscapes.RESET);
    }

    private void handleKey(int key) throws IOException {
        if (key == -1) return;
        int resolvedKey = KeyResolver.resolveKey(key, reader);
        if (listMode) handleListModeKey(resolvedKey);
        else handleOperateModeKey(resolvedKey);
    }

    private void handleListModeKey(int key) {
        switch (key) {
            case 'q', 'Q' -> { running = false; return; }
            case 27 -> { running = false; return; }
            case 't', 'T' -> { currentTheme = currentTheme.next(); colors = currentTheme.colors(); return; }
        }
        switch (key) {
            case KeyResolver.KEY_UP, 'k' -> {
                if (selectedFeature > 0) { selectedFeature--; adjustScroll(); FeatureRegistry.get(selectedFeature).reset(); }
                return;
            }
            case KeyResolver.KEY_DOWN, 'j' -> {
                if (selectedFeature < featureNames.length - 1) { selectedFeature++; adjustScroll(); FeatureRegistry.get(selectedFeature).reset(); }
                return;
            }
            case KeyResolver.KEY_PAGE_UP -> {
                int pageSize = currentHeight - TITLE_HEIGHT - STATUS_HEIGHT;
                selectedFeature = Math.max(0, selectedFeature - pageSize);
                adjustScroll();
                FeatureRegistry.get(selectedFeature).reset();
                return;
            }
            case KeyResolver.KEY_PAGE_DOWN -> {
                int pageSize = currentHeight - TITLE_HEIGHT - STATUS_HEIGHT;
                selectedFeature = Math.min(featureNames.length - 1, selectedFeature + pageSize);
                adjustScroll();
                FeatureRegistry.get(selectedFeature).reset();
                return;
            }
            case KeyResolver.KEY_HOME -> { selectedFeature = 0; scrollOffset = 0; FeatureRegistry.get(selectedFeature).reset(); return; }
            case KeyResolver.KEY_END -> { selectedFeature = featureNames.length - 1; adjustScroll(); FeatureRegistry.get(selectedFeature).reset(); return; }
        }
        int jumpIdx = switch (key) {
            case '1' -> 0; case '2' -> 1; case '3' -> 2; case '4' -> 3; case '5' -> 4;
            case '6' -> 5; case '7' -> 6; case '8' -> 7; case '9' -> 8; case '0' -> 9;
            default -> -1;
        };
        if (jumpIdx >= 0 && jumpIdx < featureNames.length) {
            selectedFeature = jumpIdx;
            adjustScroll();
            FeatureRegistry.get(selectedFeature).reset();
            return;
        }
        if (key == '\n' || key == '\r') {
            listMode = false;
            FeatureRegistry.get(selectedFeature).reset();
        }
    }

    private boolean sidebarFocused = false; // operate模式下左侧列表是否获得焦点

    private void handleOperateModeKey(int key) {
        if (sidebarFocused) {
            // 左侧列表焦点：ESC 回到列表模式，回车切到右侧内容
            if (key == 27) { listMode = true; sidebarFocused = false; return; }
            if (key == '\n' || key == '\r') {
                sidebarFocused = false;
                FeatureRegistry.get(selectedFeature).reset();
                return;
            }
            // 左侧列表导航
            if (key == KeyResolver.KEY_UP || key == 'k') {
                if (selectedFeature > 0) {
                    selectedFeature--;
                    adjustScroll();
                    FeatureRegistry.get(selectedFeature).reset();
                }
            } else if (key == KeyResolver.KEY_DOWN || key == 'j') {
                if (selectedFeature < featureNames.length - 1) {
                    selectedFeature++;
                    adjustScroll();
                    FeatureRegistry.get(selectedFeature).reset();
                }
            }
        } else {
            // 右侧内容焦点：ESC 回到主列表
            if (key == 27) { listMode = true; sidebarFocused = false; return; }
            FeatureRegistry.get(selectedFeature).handleKey(key);
        }
    }

    private void adjustScroll() {
        int visibleHeight;
        if (listMode) {
            visibleHeight = currentHeight - TITLE_HEIGHT - STATUS_HEIGHT;
        } else {
            visibleHeight = currentHeight - TITLE_HEIGHT - STATUS_HEIGHT - 2;
        }
        visibleHeight = Math.max(1, visibleHeight);
        if (selectedFeature < scrollOffset) {
            scrollOffset = selectedFeature;
        } else if (selectedFeature >= scrollOffset + visibleHeight) {
            scrollOffset = selectedFeature - visibleHeight + 1;
        }
        int maxOffset = Math.max(0, featureNames.length - visibleHeight);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));
    }

    public static void main(String[] args) {
        // 强制使用ASCII字符集，避免Windows终端Unicode显示问题
        System.setProperty("cli.tui.forceAscii", "true");

        try {
            Terminal terminal = createTerminal();
            ExampleApp app = new ExampleApp(terminal, terminal.reader());
            app.run();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Terminal createTerminal() throws Exception {
        System.setProperty("jline.terminal.ffm", "disabled");
        System.setProperty("file.encoding", "UTF-8");
        if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
            try { Runtime.getRuntime().exec(new String[]{"cmd", "/c", "chcp 65001"}).waitFor(); } catch (Exception ignored) {}
        }
        try {
            return TerminalBuilder.builder().system(true).dumb(false)
                .encoding(java.nio.charset.StandardCharsets.UTF_8).build();
        } catch (Exception e) {
            System.err.println("Warning: Could not create system terminal: " + e.getMessage());
            return TerminalBuilder.builder().dumb(true)
                .encoding(java.nio.charset.StandardCharsets.UTF_8).build();
        }
    }
}
