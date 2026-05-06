package com.cli.example.feature;

import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.CharsetManager;
import com.cli.tui.theme.ThemeColors;

/**
 * 字符集切换功能 - 展示三种边框策略
 */
public class CharsetFeature extends FeatureAdapter {

    private final CharsetManager cm = CharsetManager.getInstance();

    public CharsetFeature() {
        super("Charset", "字符集 - 边框样式切换");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("CharsetManager 字符集管理器演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 当前字符集
        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("当前字符集: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(cm.getCharsetName()).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n\n");

        // 字符集选项（使用 ASCII 替代 Unicode 字符）
        sb.append("  ").append(colors.mutedFgAnsi()).append("[1] Unicode (+---+|+++)").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append("  ").append(colors.mutedFgAnsi()).append("[2] ASCII  (+-+++|+++)").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append("  ").append(colors.mutedFgAnsi()).append("[3] Custom (=::..''+++)").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 边框字符对照表（使用 ASCII 替代）
        sb.append(colors.titleFgAnsi()).append("边框字符对照表:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append("  +----+----+  ").append(colors.accentFgAnsi()).append("tl  ").append(colors.mutedFgAnsi()).append("左上角\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  |    |    |  ").append(colors.accentFgAnsi()).append("vl  ").append(colors.mutedFgAnsi()).append("垂直线\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  +----+----+  ").append(colors.accentFgAnsi()).append("hl  ").append(colors.mutedFgAnsi()).append("水平线\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  |    |    |  ").append(colors.accentFgAnsi()).append("tr  ").append(colors.mutedFgAnsi()).append("右上角\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  +----+----+  ").append(colors.accentFgAnsi()).append("bl  ").append(colors.mutedFgAnsi()).append("左下角\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("               ").append(colors.accentFgAnsi()).append("br  ").append(colors.mutedFgAnsi()).append("右下角\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("               ").append(colors.accentFgAnsi()).append("ml  ").append(colors.mutedFgAnsi()).append("左中连接\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("               ").append(colors.accentFgAnsi()).append("mr  ").append(colors.mutedFgAnsi()).append("右中连接\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n");

        // 特殊字符对照（使用 ASCII 替代）
        sb.append(colors.titleFgAnsi()).append("特殊字符对照表:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append("  ").append(colors.accentFgAnsi()).append("^v<>").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  ").append(colors.mutedFgAnsi()).append("arrows  箭头\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  ").append(colors.accentFgAnsi()).append("[y]/[n]").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  ").append(colors.mutedFgAnsi()).append("yes/no  对错\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  ").append(colors.accentFgAnsi()).append("*+-").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("  ").append(colors.mutedFgAnsi()).append("star/bullet  星点\n").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n");

        // 边框示例
        sb.append(colors.titleFgAnsi()).append("边框示例:").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        sb.append(renderBorderDemo(colors, width)).append("\n");

        // 提示
        sb.append("\n");
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[1/2/3] 切换字符集  [R] 重置", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    private String renderBorderDemo(ThemeColors colors, int width) {
        StringBuilder sb = new StringBuilder();
        int demoW = Math.min(40, width);

        // 使用 CharsetManager 的方法构建边框
        CharsetManager cm = CharsetManager.getInstance();
        String borderC = colors.borderFgAnsi();

        sb.append(borderC).append(cm.tl());
        sb.append(cm.hl().repeat(Math.max(0, demoW - 2)));
        sb.append(cm.tr()).append(AnsiEscapes.RESET).append("\n");

        sb.append(borderC).append(cm.vl()).append(AnsiEscapes.RESET);
        sb.append(" ").append(colors.fgAnsi()).append("Demo Border").append(AnsiEscapes.RESET);
        sb.append(" ".repeat(Math.max(0, demoW - 14)));
        sb.append(borderC).append(cm.vl()).append(AnsiEscapes.RESET).append("\n");

        sb.append(borderC).append(cm.bl());
        sb.append(cm.hl().repeat(Math.max(0, demoW - 2)));
        sb.append(cm.br()).append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        char c = Character.toLowerCase((char) key);
        if (c == '1') {
            cm.setCharsetType(CharsetManager.CharsetType.UNICODE);
        } else if (c == '2') {
            cm.setCharsetType(CharsetManager.CharsetType.ASCII);
        } else if (c == '3') {
            cm.setCharsetType(CharsetManager.CharsetType.CUSTOM);
        }
    }

    @Override
    public void reset() {
        cm.setCharsetType(CharsetManager.CharsetType.ASCII);
    }
}