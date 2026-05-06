package com.cli.example;

import com.cli.tui.TuiApp;
import com.cli.tui.app.CliApplication;
import com.cli.tui.component.*;
import com.cli.tui.component.adapter.AnimatedFeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.layout.LayoutManager;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;
import com.cli.example.feature.FeatureRegistry;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * GalleryApp - CLI TUI 组件展示应用
 * Category Tabs + 左右两栏（ComponentList + MiniPreview）
 */
public class GalleryApp extends TuiApp {

    // 布局组件
    private TitleBar titleBar;
    private CategoryTabs categoryTabs;
    private ComponentList componentList;
    private MiniPreview miniPreview;
    private StatusBar statusBar;
    private SearchOverlay searchOverlay;

    // 状态
    private ComponentCategory currentCategory = ComponentCategory.BASIC;
    private List<FeatureEntry> currentEntries = new ArrayList<>();
    private int selectedFeatureGlobalIdx = -1;

    // 模式
    private boolean detailMode = false;
    private boolean searchMode = false;

    // 布局参数
    private int listWidth = 22;

    public GalleryApp(Terminal terminal, NonBlockingReader reader) {
        this.terminal = terminal;
        this.reader = reader;
    }

    @Override
    protected void initLayout(int w, int h) {
        listWidth = Math.max(22, Math.min(30, w / 4));
        layout.update(w, h, LayoutManager.OVERHEAD_WITH_TABS, listWidth, 1);

        // TitleBar
        titleBar = new TitleBar(" CLI TUI Component Gallery ", w);
        titleBar.theme(colors);

        // CategoryTabs
        categoryTabs = new CategoryTabs(w);
        for (ComponentCategory cat : ComponentCategory.ordered()) {
            categoryTabs.addTab(cat.getName(), cat.getCount());
        }
        categoryTabs.setSelectedIndex(currentCategory.ordinal());
        categoryTabs.theme(colors);

        // ComponentList
        componentList = new ComponentList(layout.listW(), layout.contentH());
        componentList.theme(colors);
        componentList.onSelect(idx -> {
            if (idx >= 0 && idx < currentEntries.size()) {
                selectedFeatureGlobalIdx = currentEntries.get(idx).globalIndex;
                updatePreview();
            }
        });

        // MiniPreview
        miniPreview = new MiniPreview(Math.max(20, layout.previewW()), layout.contentH());
        miniPreview.theme(colors);

        // StatusBar
        statusBar = new StatusBar(w);
        statusBar.theme(colors);

        // SearchOverlay
        searchOverlay = new SearchOverlay();
        searchOverlay.theme(colors);

        // 刷新当前分类
        loadCategory(currentCategory);
    }

    @Override
    protected String render(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        if (detailMode) {
            return renderDetailMode(w, h);
        }

        // ===== 第1行：TitleBar（带上下边框占2行）=====
        String titleBarContent = titleBar.setRightInfo(currentTheme.name() + " | " + FeatureRegistry.count() + " comps | B=Border").render();
        int titleDw = AnsiUtils.displayWidth(titleBarContent);
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(w - 2)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(titleBarContent);
        if (titleDw < w - 2) sb.append(" ".repeat(w - 2 - titleDw));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(w - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        // ===== 第4-6行：CategoryTabs（已有边框，3行）=====
        sb.append(categoryTabs.render()).append("\n");

        // ===== 内容区两栏 =====
        // 更新组件列表尺寸（高度 = 内容行 + 上下边框2行）
        componentList.resize(layout.listW(), layout.listTotalH());
        miniPreview.resize(Math.max(20, layout.previewW()), layout.contentH());

        // 内容区顶部边框
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(layout.listContentW())).append(borderChars.tDown())
          .append(borderChars.hLine(layout.previewW())).append(borderChars.topRight()).append(reset).append("\n");

        // ComponentList 内容行（不含自带边框）
        String[] leftLines = componentList.renderContentLines(layout.listContentW());
        String[] rightLines = miniPreview.render().split("\n", -1);

        int leftContentW = layout.listContentW();
        for (int i = 0; i < layout.contentH(); i++) {
            // 左栏：内容填充到 leftContentW 宽度
            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < leftLines.length) {
                String content = leftLines[i];
                int cw = AnsiUtils.displayWidth(content);
                sb.append(content);
                if (cw < leftContentW) sb.append(" ".repeat(leftContentW - cw));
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

            // 右边框
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 内容区底部边框
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(layout.listContentW())).append(borderChars.tUp())
          .append(borderChars.hLine(layout.previewW())).append(borderChars.bottomRight()).append(reset).append("\n");

        // ===== StatusBar =====
        sb.append(renderStatusBar(w));

        // 搜索覆盖层
        if (searchMode) {
            sb.append(searchOverlay.renderCentered(w, h));
        }

        return sb.toString();
    }

    private String renderDetailMode(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        Feature feat = FeatureRegistry.get(selectedFeatureGlobalIdx);
        int innerW = w - 2;
        // 行数预算：顶边框1 + 标题1 + 分隔线1 + 内容 + 底边框1 + StatusBar1 = h
        // 所以内容行数 = h - 5
        int contentH = Math.max(1, h - 5);

        // 标题行
        String title = " " + feat.name();
        String desc = feat.description();
        if (!desc.isEmpty()) title += " - " + desc;
        String escHint = " ESC Back ";
        int escW = escHint.length();
        int titleW = AnsiUtils.displayWidth(title);
        int titlePad = Math.max(0, innerW - titleW - escW);

        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset);
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD).append(title).append(reset);
        sb.append(" ".repeat(titlePad));
        sb.append(colors.mutedFgAnsi()).append(escHint).append(reset);
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(reset).append("\n");

        // Feature 内容（严格限制行数，确保不超出屏幕）
        String content = feat.render(innerW, contentH, colors);
        String[] lines = content.split("\n", -1);
        for (int i = 0; i < contentH; i++) {
            sb.append(border).append(borderChars.vertical()).append(reset);
            if (i < lines.length) {
                String line = lines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > innerW) {
                    sb.append(AnsiUtils.truncateToWidth(line, innerW));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, innerW - lineW)));
                }
            } else {
                sb.append(" ".repeat(innerW));
            }
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset).append("\n");

        // StatusBar
        sb.append(renderStatusBar(w));

        return sb.toString();
    }

    private String renderStatusBar(int w) {
        String left;
        if (detailMode) {
            left = featName(selectedFeatureGlobalIdx);
        } else {
            left = currentCategory.getName() + "(" + currentCategory.getCount() + ")";
            if (selectedFeatureGlobalIdx >= 0) {
                left += " | " + (selectedFeatureGlobalIdx + 1) + "/" + FeatureRegistry.count();
            }
        }
        left = "[" + currentBorderStyle.abbreviation() + "] " + left;

        String right;
        if (searchMode) {
            right = "Enter:Select  ESC:Cancel";
        } else if (detailMode) {
            right = "ESC:Back  T:Theme  q:Quit";
        } else {
            right = "← →:Category  ↑ ↓:Select  Enter:Demo  /:Search  T:Theme  q:Quit";
        }

        String content = " " + left;
        int contentW = AnsiUtils.displayWidth(content);
        int rightW = right.length();
        int pad = Math.max(1, w - contentW - rightW - 3);

        return colors.statusBgAnsi() + colors.statusFgAnsi() +
               content + " ".repeat(pad) + right +
               " ".repeat(Math.max(0, w - contentW - pad - rightW - 2)) +
               AnsiEscapes.RESET;
    }

    @Override
    protected boolean handleGlobalKey(int key) {
        // 退出
        if (key == 'q' && !detailMode && !searchMode) {
            running = false;
            return true;
        }

        // 主题切换
        if (key == 'T' || key == 't') {
            nextTheme();
            return true;
        }

        // 搜索模式
        if (key == '/' && !detailMode && !searchMode) {
            searchMode = true;
            searchOverlay.setQuery("");
            searchOverlay.setMatchCount(0);
            return true;
        }

        return super.handleGlobalKey(key);
    }

    @Override
    protected void dispatchKey(int key) {
        if (searchMode) {
            handleSearchKey(key);
            return;
        }

        if (detailMode) {
            handleDetailKey(key);
            return;
        }

        handleBrowseKey(key);
    }

    private void handleBrowseKey(int key) {
        // 左右键 → 切换分类
        if (key == KeyResolver.KEY_LEFT || key == 'h') {
            if (categoryTabs.getSelectedIndex() > 0) {
                categoryTabs.handleKey(key);
                loadCategory(ComponentCategory.ordered()[categoryTabs.getSelectedIndex()]);
            }
            return;
        }
        if (key == KeyResolver.KEY_RIGHT || key == 'l') {
            if (categoryTabs.getSelectedIndex() < categoryTabs.tabCount() - 1) {
                categoryTabs.handleKey(key);
                loadCategory(ComponentCategory.ordered()[categoryTabs.getSelectedIndex()]);
            }
            return;
        }

        // 上下键 → 组件列表
        if (key == KeyResolver.KEY_UP || key == 'k' || key == KeyResolver.KEY_DOWN || key == 'j'
            || key == KeyResolver.KEY_PAGE_UP || key == KeyResolver.KEY_PAGE_DOWN) {
            componentList.handleKey(key);
            return;
        }

        // Enter → 全屏 Demo
        if (key == '\n' || key == '\r') {
            if (selectedFeatureGlobalIdx >= 0) {
                detailMode = true;
                FeatureRegistry.get(selectedFeatureGlobalIdx).reset();
            }
            return;
        }
    }

    private void handleDetailKey(int key) {
        // 先传给 Feature，让它有机会消费 ESC（关闭子菜单等）
        if (selectedFeatureGlobalIdx >= 0) {
            Feature feat = FeatureRegistry.get(selectedFeatureGlobalIdx);
            if (key == 27 && feat.isInteracting()) {
                feat.handleKey(key); // 关闭子菜单/对话框
                return; // 不退出 detailMode
            }
            // 非 ESC 或 Feature 未交互时，正常传递
            if (key != 27) {
                feat.handleKey(key);
            }
        }
        if (key == 27) { // ESC 退出 detailMode
            detailMode = false;
        }
    }

    private void handleSearchKey(int key) {
        if (key == 27) { // ESC
            searchMode = false;
            return;
        }
        if (key == '\n' || key == '\r') { // Enter
            searchMode = false;
            if (selectedFeatureGlobalIdx >= 0) {
                detailMode = true;
                FeatureRegistry.get(selectedFeatureGlobalIdx).reset();
            }
            return;
        }
        // 输入字符
        searchOverlay.handleKey(key);
        // 执行搜索
        performSearch();
    }

    private void performSearch() {
        String query = searchOverlay.getQuery().toLowerCase();
        if (query.isEmpty()) {
            loadCategory(currentCategory);
            searchOverlay.setMatchCount(0);
            return;
        }

        // 搜索所有 Feature
        List<FeatureEntry> matches = new ArrayList<>();
        String[] names = FeatureRegistry.names();
        String[] descs = FeatureRegistry.descriptions();
        for (int i = 0; i < names.length; i++) {
            if (names[i].toLowerCase().contains(query) || descs[i].toLowerCase().contains(query)) {
                matches.add(new FeatureEntry(names[i], descs[i], i));
            }
        }

        currentEntries = matches;
        searchOverlay.setMatchCount(matches.size());

        List<String> matchNames = matches.stream().map(e -> e.name).collect(Collectors.toList());
        componentList.setItems(matchNames);
        if (!matches.isEmpty()) {
            selectedFeatureGlobalIdx = matches.get(0).globalIndex;
            updatePreview();
        }
    }

    @Override
    protected void onAnimationTick() {
        if (selectedFeatureGlobalIdx >= 0) {
            Feature feat = FeatureRegistry.get(selectedFeatureGlobalIdx);
            if (feat instanceof AnimatedFeatureAdapter af) {
                af.tick();
            }
        }
    }

    @Override
    protected void onThemeChanged(ThemeColors colors) {
        if (titleBar != null) titleBar.theme(colors);
        if (categoryTabs != null) categoryTabs.theme(colors);
        if (componentList != null) componentList.theme(colors);
        if (miniPreview != null) miniPreview.theme(colors);
        if (statusBar != null) statusBar.theme(colors);
        if (searchOverlay != null) searchOverlay.theme(colors);
    }

    // ========== 辅助方法 ==========

    private void loadCategory(ComponentCategory category) {
        this.currentCategory = category;
        String[] allNames = FeatureRegistry.names();
        String[] allDescs = FeatureRegistry.descriptions();

        currentEntries = new ArrayList<>();
        for (String compName : category.getComponentNames()) {
            for (int i = 0; i < allNames.length; i++) {
                if (allNames[i].equals(compName)) {
                    currentEntries.add(new FeatureEntry(allNames[i], allDescs[i], i));
                    break;
                }
            }
        }

        List<String> names = currentEntries.stream().map(e -> e.name).collect(Collectors.toList());
        componentList.setItems(names);
        componentList.theme(colors);

        if (!currentEntries.isEmpty()) {
            selectedFeatureGlobalIdx = currentEntries.get(0).globalIndex;
        }
        updatePreview();
    }

    private void updatePreview() {
        if (selectedFeatureGlobalIdx < 0) return;
        Feature feat = FeatureRegistry.get(selectedFeatureGlobalIdx);
        String[] allDescs = FeatureRegistry.descriptions();

        int previewW = miniPreview.getWidth();
        int previewH = miniPreview.getHeight();
        String demoContent = feat.render(previewW, previewH, colors);
        miniPreview.setContent(feat.name(), allDescs[selectedFeatureGlobalIdx], demoContent);
    }

    private String featName(int idx) {
        if (idx < 0 || idx >= FeatureRegistry.count()) return "";
        return FeatureRegistry.names()[idx];
    }

    /**
     * 去掉 ComponentList 内容行的首尾边框字符 │...│，提取纯内容
     */
    private String stripBorder(String line, int contentWidth) {
        if (line == null || line.isEmpty()) return "";
        char vert = borderChars.vertical();
        // 找到第一个垂直线之后的内容
        int start = 0;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == vert) {
                start = i + 1;
                break;
            }
        }
        // 截取到最后一个垂直线之前的内容
        int end = line.length();
        for (int i = line.length() - 1; i >= start; i--) {
            char ch = line.charAt(i);
            if (ch == vert) {
                end = i;
                break;
            }
        }
        String content = line.substring(start, end);
        // 如果超出目标宽度，截断
        int cw = AnsiUtils.displayWidth(content);
        if (cw > contentWidth) {
            return AnsiUtils.truncateToWidth(content, contentWidth);
        }
        return content;
    }

    public static void main(String[] args) {
        new CliApplication() {
            protected String getAppName() { return "CLI Gallery"; }
            protected void onBeforeStart() {
                // Windows 终端强制 ASCII 边框，避免 Unicode 显示为 ?
                System.setProperty("cli.tui.forceAscii", "true");
            }
            protected TuiApp createTuiApp(Terminal terminal, NonBlockingReader reader) {
                return new GalleryApp(terminal, reader);
            }
        }.run(args);
    }

    /**
     * Feature 条目数据
     */
    private static class FeatureEntry {
        final String name;
        final String description;
        final int globalIndex;

        FeatureEntry(String name, String description, int globalIndex) {
            this.name = name;
            this.description = description;
            this.globalIndex = globalIndex;
        }
    }
}
