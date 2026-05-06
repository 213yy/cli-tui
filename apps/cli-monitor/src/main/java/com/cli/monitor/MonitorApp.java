package com.cli.monitor;

import com.cli.tui.TuiApp;
import com.cli.tui.app.CliApplication;
import com.cli.tui.component.*;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.layout.LayoutManager;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 系统监控交互式 TUI 应用
 * 基于 TuiApp 框架，Dashboard 型布局
 */
public class MonitorApp extends TuiApp {

    private static final String ORANGE = AnsiEscapes.fg256(255, 140, 66);
    private static final String DIM = AnsiEscapes.fg256(128, 128, 128);
    private static final String GREEN = AnsiEscapes.fg256(91, 245, 160);
    private static final String RED = AnsiEscapes.fg256(245, 91, 91);
    private static final String CYAN = AnsiEscapes.fg256(91, 158, 245);
    private static final String YELLOW = AnsiEscapes.fg256(255, 215, 0);
    private static final String RESET = AnsiEscapes.RESET;
    private static final String BOLD = AnsiEscapes.BOLD;

    private static final int PANEL_OVERVIEW = 0;
    private static final int PANEL_CPU = 1;
    private static final int PANEL_MEMORY = 2;
    private static final int PANEL_DISK = 3;
    private static final int PANEL_NETWORK = 4;
    private static final int PANEL_PROCESS = 5;
    private static final String[] PANEL_NAMES = {"Overview", "CPU", "Memory", "Disk", "Network", "Process"};

    // UI 组件
    private CategoryTabs viewTabs;
    private ComponentList panelNav;
    private MiniPreview dataPanel;

    // 数据
    private double cpuUsage = 45.0;
    private double memUsed = 16.2;
    private double memTotal = 64.0;
    private double memUsage = 0.0;
    private double diskUsage = 67.0;
    private double networkIn = 125.0;
    private double networkOut = 89.0;
    private List<ProcessInfo> processes = new ArrayList<>();
    private int selectedProcess = 0;
    private final Random rand = new Random();

    public MonitorApp(Terminal terminal, NonBlockingReader reader) {
        this.terminal = terminal;
        this.reader = reader;
        this.colors = currentTheme.colors();
        initProcesses();
        loadSystemInfo();
    }

    @Override
    protected void initLayout(int w, int h) {
        layout.update(w, h, LayoutManager.OVERHEAD_WITH_TABS, 18, 1);

        // 视图标签
        viewTabs = new CategoryTabs(w);
        for (String name : PANEL_NAMES) {
            viewTabs.addTab(name, 1);
        }
        viewTabs.theme(colors);

        // 左侧面板导航
        panelNav = new ComponentList(layout.listW(), layout.listTotalH());
        panelNav.theme(colors);
        panelNav.setItems(List.of(PANEL_NAMES));
        panelNav.onSelect(idx -> {
            viewTabs.setSelectedIndex(idx);
        });

        // 右侧数据面板
        dataPanel = new MiniPreview(Math.max(20, layout.previewW()), layout.contentH());
        dataPanel.theme(colors);
    }

    @Override
    protected String render(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        // TitleBar（带边框）
        String titleContent = new TitleBar(" System Monitor ", w - 2)
            .setLeftInfo(getStatusDot() + " Running")
            .setRightInfo(currentTheme.name() + " | B=Border")
            .render();
        int titleDw = AnsiUtils.displayWidth(titleContent);
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(w - 2)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(titleContent);
        if (titleDw < w - 2) sb.append(" ".repeat(w - 2 - titleDw));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(w - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        // CategoryTabs
        sb.append(viewTabs.render()).append("\n");

        // 内容区
        // 更新数据面板内容（传入内容区宽度 = previewW - 2，减去 MiniPreview 自身边框）
        updateDataPanel(Math.max(1, layout.previewW() - 2), layout.contentH());

        String[] rightLines = dataPanel.render().split("\n", -1);

        // 顶部边框
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(layout.listContentW())).append(borderChars.tDown())
          .append(borderChars.hLine(layout.previewW())).append(borderChars.topRight()).append(reset).append("\n");

        // 内容行 — 直接渲染列表项，不用 ComponentList 自带边框
        int leftContentW = layout.listContentW();
        for (int i = 0; i < layout.contentH(); i++) {
            // 左栏
            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < PANEL_NAMES.length) {
                boolean selected = (i == viewTabs.getSelectedIndex());
                String name = PANEL_NAMES[i];
                if (selected) {
                    sb.append(colors.highlightBgAnsi()).append(colors.highlightFgAnsi());
                    sb.append(BOLD).append(" >").append(name).append(RESET);
                    int pad = leftContentW - name.length() - 2;
                    if (pad > 0) sb.append(colors.highlightBgAnsi()).append(" ".repeat(pad)).append(RESET);
                } else {
                    sb.append("  ").append(name);
                    int pad = leftContentW - name.length() - 2;
                    if (pad > 0) sb.append(" ".repeat(pad));
                }
            } else {
                sb.append(" ".repeat(leftContentW));
            }

            // 分隔符
            sb.append(border).append(borderChars.vertical()).append(reset);

            // 右栏
            if (i < rightLines.length) {
                String line = rightLines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > layout.previewW()) {
                    sb.append(AnsiUtils.truncateToWidth(line, layout.previewW()));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, layout.previewW() - lineW)));
                }
            } else {
                sb.append(" ".repeat(layout.previewW()));
            }
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底部边框
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(layout.listContentW())).append(borderChars.tUp())
          .append(borderChars.hLine(layout.previewW())).append(borderChars.bottomRight()).append(reset).append("\n");

        // StatusBar
        sb.append(colors.statusBgAnsi()).append(colors.statusFgAnsi());
        String left = String.format("[%s] CPU: %.0f%% | MEM: %.0f%% | Disk: %.0f%%", currentBorderStyle.abbreviation(), cpuUsage, memUsage, diskUsage);
        String right = switch (viewTabs.getSelectedIndex()) {
            case 0 -> "< > Switch | ^ v Navigate | T:Theme | q:Quit";   // Overview
            case 1 -> "< > Switch | ^ v Navigate | T:Theme | q:Quit";   // CPU
            case 2 -> "< > Switch | ^ v Navigate | T:Theme | q:Quit";   // Memory
            case 3 -> "< > Switch | ^ v Navigate | T:Theme | q:Quit";   // Disk
            case 4 -> "< > Switch | ^ v Navigate | T:Theme | q:Quit";   // Network
            case 5 -> "^ v Navigate | Enter:Detail | T:Theme | q:Quit"; // Process
            default -> "T:Theme | q:Quit";
        };
        int leftW = left.length();
        int rightW = right.length();
        int pad = Math.max(1, w - leftW - rightW - 3);
        sb.append(" ").append(left).append(" ".repeat(pad)).append(right)
          .append(" ".repeat(Math.max(0, w - leftW - pad - rightW - 3))).append(reset);

        return sb.toString();
    }

    @Override
    protected boolean handleGlobalKey(int key) {
        if (key == 'q') { running = false; return true; }
        if (key == 'T' || key == 't') { nextTheme(); return true; }
        return super.handleGlobalKey(key);
    }

    @Override
    protected void dispatchKey(int key) {
        switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                viewTabs.handleKey(key);
                panelNav.setSelectedIndex(viewTabs.getSelectedIndex());
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                viewTabs.handleKey(key);
                panelNav.setSelectedIndex(viewTabs.getSelectedIndex());
            }
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> panelNav.handleKey(key);
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> panelNav.handleKey(key);
            case '1' -> { viewTabs.setSelectedIndex(0); panelNav.setSelectedIndex(0); }
            case '2' -> { viewTabs.setSelectedIndex(1); panelNav.setSelectedIndex(1); }
            case '3' -> { viewTabs.setSelectedIndex(2); panelNav.setSelectedIndex(2); }
            case '4' -> { viewTabs.setSelectedIndex(3); panelNav.setSelectedIndex(3); }
            case '5' -> { viewTabs.setSelectedIndex(4); panelNav.setSelectedIndex(4); }
            case '6' -> { viewTabs.setSelectedIndex(5); panelNav.setSelectedIndex(5); }
        }
    }

    @Override
    protected void onAnimationTick() {
        // 模拟 CPU 使用率变化
        cpuUsage = Math.max(10, Math.min(95, cpuUsage + (rand.nextDouble() - 0.5) * 10));
        memUsage = (memUsed / memTotal) * 100;
    }

    @Override
    protected void onThemeChanged(ThemeColors newColors) {
        this.colors = newColors;
        if (viewTabs != null) viewTabs.theme(newColors);
        if (panelNav != null) panelNav.theme(newColors);
        if (dataPanel != null) dataPanel.theme(newColors);
    }

    // ===== 辅助方法 =====

    private String getStatusDot() {
        if (cpuUsage < 70) return GREEN + "*";
        if (cpuUsage < 90) return YELLOW + "*";
        return RED + "*";
    }

    private void updateDataPanel(int w, int h) {
        int currentPanel = viewTabs.getSelectedIndex();
        StringBuilder content = new StringBuilder();

        switch (currentPanel) {
            case PANEL_OVERVIEW -> renderOverviewContent(content, w, h);
            case PANEL_CPU -> renderCpuContent(content, w, h);
            case PANEL_MEMORY -> renderMemoryContent(content, w, h);
            case PANEL_DISK -> renderDiskContent(content, w, h);
            case PANEL_NETWORK -> renderNetworkContent(content, w, h);
            case PANEL_PROCESS -> renderProcessContent(content, w, h);
        }

        dataPanel.setContent(PANEL_NAMES[currentPanel], getPanelDesc(currentPanel), content.toString());
    }

    private String getPanelDesc(int panel) {
        return switch (panel) {
            case PANEL_OVERVIEW -> "System overview";
            case PANEL_CPU -> "CPU usage and info";
            case PANEL_MEMORY -> "Memory usage";
            case PANEL_DISK -> "Disk usage";
            case PANEL_NETWORK -> "Network traffic";
            case PANEL_PROCESS -> "Running processes";
            default -> "";
        };
    }

    private void renderOverviewContent(StringBuilder sb, int w, int h) {
        int gap = 1;
        int cardW = (w - gap * 2) / 3;
        // 3 张卡片水平排列，每行渲染所有卡片的同一行
        String[] titles = {"CPU Usage", "Memory", "Disk"};
        String[] values = {
            String.format("%.1f%%", cpuUsage),
            String.format("%.1f/%.0f GB", memUsed, memTotal),
            String.format("%.0f%%", diskUsage)
        };
        String[] colors = {cpuColor(cpuUsage), memColor(), diskColor()};
        String[][] cardLines = new String[3][];
        for (int c = 0; c < 3; c++) {
            cardLines[c] = renderCardLines(titles[c], values[c], colors[c], cardW);
        }
        for (int row = 0; row < 4; row++) {
            for (int c = 0; c < 3; c++) {
                if (c > 0) sb.append(" ".repeat(gap));
                sb.append(cardLines[c][row]);
            }
            sb.append("\n");
        }
    }

    private String[] renderCardLines(String title, String value, String color, int width) {
        int innerW = Math.max(2, width - 2);
        return new String[]{
            ORANGE + borderChars.topLeft() + borderChars.hLine(innerW) + borderChars.topRight() + RESET,
            ORANGE + borderChars.vertical() + RESET + " " + DIM + title + RESET + " ".repeat(Math.max(0, innerW - title.length() - 1)) + ORANGE + borderChars.vertical() + RESET,
            ORANGE + borderChars.vertical() + RESET + " " + color + BOLD + value + RESET + " ".repeat(Math.max(0, innerW - AnsiUtils.displayWidth(value) - 1)) + ORANGE + borderChars.vertical() + RESET,
            ORANGE + borderChars.bottomLeft() + borderChars.hLine(innerW) + borderChars.bottomRight() + RESET
        };
    }

    private void renderCpuContent(StringBuilder sb, int w, int h) {
        sb.append(BOLD).append("CPU Usage:").append(RESET).append(" ").append(cpuColor(cpuUsage))
          .append(String.format("%.1f%%", cpuUsage)).append(RESET).append("\n\n");
        sb.append(renderBar((int) cpuUsage, w - 4)).append("\n\n");
        sb.append(DIM).append("Cores:    ").append(RESET).append(CYAN).append("12").append(RESET).append("\n");
        sb.append(DIM).append("Speed:    ").append(RESET).append(CYAN).append("3.8 GHz").append(RESET).append("\n");
        sb.append(DIM).append("Temp:     ").append(RESET).append(CYAN).append("45C").append(RESET).append("\n");
    }

    private void renderMemoryContent(StringBuilder sb, int w, int h) {
        sb.append(BOLD).append("Memory Usage:").append(RESET).append(" ").append(memColor())
          .append(String.format("%.1f%%", memUsage)).append(RESET).append("\n\n");
        sb.append(renderBar((int) memUsage, w - 4)).append("\n\n");
        sb.append(DIM).append("Used:     ").append(RESET).append(CYAN).append(String.format("%.1f GB", memUsed)).append(RESET).append("\n");
        sb.append(DIM).append("Free:     ").append(RESET).append(CYAN).append(String.format("%.1f GB", memTotal - memUsed)).append(RESET).append("\n");
        sb.append(DIM).append("Total:    ").append(RESET).append(CYAN).append(String.format("%.0f GB", memTotal)).append(RESET).append("\n");
    }

    private void renderDiskContent(StringBuilder sb, int w, int h) {
        sb.append(BOLD).append("Disk Usage:").append(RESET).append(" ").append(diskColor())
          .append(String.format("%.0f%%", diskUsage)).append(RESET).append("\n\n");
        sb.append(renderBar((int) diskUsage, w - 4)).append("\n\n");
        sb.append(DIM).append("Used:     ").append(RESET).append(CYAN).append("335 GB (67%)").append(RESET).append("\n");
        sb.append(DIM).append("Free:     ").append(RESET).append(CYAN).append("165 GB").append(RESET).append("\n");
        sb.append(DIM).append("Total:    ").append(RESET).append(CYAN).append("500 GB").append(RESET).append("\n");
    }

    private void renderNetworkContent(StringBuilder sb, int w, int h) {
        sb.append(BOLD).append("Network Traffic:").append(RESET).append("\n\n");
        sb.append(DIM).append("eth0:     ").append(RESET).append(GREEN).append("1.2 Gbps").append(RESET).append("\n");
        sb.append(DIM).append("wifi:     ").append(RESET).append(CYAN).append("450 Mbps").append(RESET).append("\n");
        sb.append(DIM).append("In:       ").append(RESET).append(GREEN).append(String.format("%.0f MB/s", networkIn)).append(RESET).append("\n");
        sb.append(DIM).append("Out:      ").append(RESET).append(YELLOW).append(String.format("%.0f MB/s", networkOut)).append(RESET).append("\n");
    }

    private void renderProcessContent(StringBuilder sb, int w, int h) {
        TableComponent table = new TableComponent(8, 12, 12, 10, 10)
            .title("Processes")
            .headers("Name", "Status", "CPU", "Memory", "User");
        for (ProcessInfo p : processes) {
            String statusColor = p.status.equals("Running") ? GREEN : DIM;
            table.addRow(p.name, statusColor + p.status + RESET, p.cpu, p.memory, p.user);
        }
        sb.append(table.render());
    }

    private String renderCard(String title, String value, String color, int width) {
        StringBuilder sb = new StringBuilder();
        sb.append(ORANGE).append(borderChars.topLeft()).append(borderChars.hLine(Math.max(2, width - 2))).append(borderChars.topRight()).append(RESET).append("\n");
        sb.append(ORANGE).append(borderChars.vertical()).append(RESET).append(" ").append(DIM).append(title).append(RESET);
        sb.append(" ".repeat(Math.max(0, width - title.length() - 4))).append(ORANGE).append(borderChars.vertical()).append(RESET).append("\n");
        sb.append(ORANGE).append(borderChars.vertical()).append(RESET).append(" ").append(color).append(BOLD).append(value).append(RESET);
        sb.append(" ".repeat(Math.max(0, width - AnsiUtils.displayWidth(value) - 4))).append(ORANGE).append(borderChars.vertical()).append(RESET).append("\n");
        sb.append(ORANGE).append(borderChars.bottomLeft()).append(borderChars.hLine(Math.max(2, width - 2))).append(borderChars.bottomRight()).append(RESET);
        return sb.toString();
    }

    private String renderBar(int value, int width) {
        int filled = Math.max(0, Math.min(width, (value * width) / 100));
        int empty = width - filled;
        String color = value < 70 ? GREEN : value < 90 ? YELLOW : RED;
        return "[" + color + "#".repeat(filled) + DIM + ".".repeat(empty) + RESET + "] " + value + "%";
    }

    private String stripBorder(String line, int maxWidth) {
        if (line == null) return "";
        char vert = borderChars.vertical();
        int start = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == vert) { start = i + 1; break; }
        }
        int end = line.length();
        for (int i = line.length() - 1; i >= start; i--) {
            if (line.charAt(i) == vert) { end = i; break; }
        }
        String content = start < end ? line.substring(start, end) : "";
        int cw = AnsiUtils.displayWidth(content);
        if (cw > maxWidth) return AnsiUtils.truncateToWidth(content, maxWidth);
        return content;
    }

    private String cpuColor(double usage) { return usage < 70 ? GREEN : usage < 90 ? YELLOW : RED; }
    private String memColor() { return memUsage < 70 ? GREEN : memUsage < 90 ? YELLOW : RED; }
    private String diskColor() { return diskUsage < 70 ? GREEN : diskUsage < 90 ? YELLOW : RED; }

    private void initProcesses() {
        processes.add(new ProcessInfo("java", "Running", "2.3%", "1.2 GB", "root"));
        processes.add(new ProcessInfo("chrome", "Running", "15.7%", "2.8 GB", "user"));
        processes.add(new ProcessInfo("code", "Running", "8.2%", "1.5 GB", "user"));
        processes.add(new ProcessInfo("node", "Running", "3.1%", "512 MB", "user"));
        processes.add(new ProcessInfo("python", "Sleeping", "1.2%", "256 MB", "user"));
        processes.add(new ProcessInfo("docker", "Running", "0.8%", "180 MB", "root"));
        processes.add(new ProcessInfo("postgres", "Running", "2.5%", "890 MB", "postgres"));
        processes.add(new ProcessInfo("redis", "Running", "0.5%", "45 MB", "redis"));
    }

    private void loadSystemInfo() {
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("windows")) loadWindowsInfo();
            else loadUnixInfo();
        } catch (Exception ignored) {}
    }

    private void loadWindowsInfo() {
        try {
            ProcessBuilder pb = new ProcessBuilder("wmic", "cpu", "get", "loadpercentage");
            pb.redirectErrorStream(true);
            BufferedReader br = new BufferedReader(new InputStreamReader(pb.start().getInputStream()));
            br.readLine();
            String line = br.readLine();
            if (line != null) cpuUsage = Math.max(10, Math.min(95, Double.parseDouble(line.trim())));
        } catch (Exception ignored) {}
    }

    private void loadUnixInfo() {
        try {
            if (Files.exists(Paths.get("/proc/stat"))) {
                String stat = Files.readString(Paths.get("/proc/stat"));
                for (String l : stat.split("\n")) {
                    if (l.startsWith("cpu ")) {
                        String[] p = l.split("\\s+");
                        if (p.length >= 5) {
                            long user = Long.parseLong(p[1]);
                            long idle = Long.parseLong(p[4]);
                            long total = user + Long.parseLong(p[2]) + Long.parseLong(p[3]) + idle;
                            cpuUsage = Math.max(10, Math.min(95, (double) user / total * 100));
                        }
                        break;
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private static class ProcessInfo {
        String name, status, cpu, memory, user;
        ProcessInfo(String name, String status, String cpu, String memory, String user) {
            this.name = name; this.status = status; this.cpu = cpu; this.memory = memory; this.user = user;
        }
    }

    public static void main(String[] args) {
        new CliApplication() {
            protected String getAppName() { return "CLI Monitor"; }
            protected TuiApp createTuiApp(Terminal terminal, NonBlockingReader reader) {
                return new MonitorApp(terminal, reader);
            }
        }.run(args);
    }
}
