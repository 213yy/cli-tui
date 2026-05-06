package com.cli.example.feature;

import com.cli.tui.component.AccordionComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 手风琴功能 - 可折叠面板
 */
public class AccordionFeature extends FeatureAdapter {

    private final AccordionComponent accordion;

    public AccordionFeature() {
        super("Accordion", "手风琴 - 可折叠面板");
        this.accordion = new AccordionComponent();
        accordion.addPanel("Getting Started", "欢迎使用本应用！\n\n本指南将帮助您快速上手。\n\n• 首先创建账户\n• 然后配置您的个人资料\n• 最后探索各项功能");
        accordion.addPanel("Installation Guide", "系统要求：\n\n• Node.js 16+\n• 4GB 内存最低\n• 500MB 磁盘空间\n\n安装步骤：\n\n1. 下载安装程序\n2. 运行安装向导\n3. 按照提示完成安装");
        accordion.addPanel("Configuration", "配置选项：\n\n• 主题：浅色/深色/系统\n• 语言：英语/中文/日语\n• 时区：自动检测\n• 通知：启用/禁用");
        accordion.addPanel("Troubleshooting", "常见问题：\n\n问：应用无法启动？\n答：检查端口 3000 是否可用。\n\n问：登录失败？\n答：验证您的凭据。\n\n问：性能缓慢？\n答：清除缓存并重新启动。");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        accordion.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("AccordionComponent 手风琴组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 手风琴面板（保持合适宽度）
        accordion.resize(Math.min(50, width), accordion.getHeight());
        sb.append(accordion.render()).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        accordion.handleKey(key);
    }

    @Override
    public void reset() {
        // AccordionComponent 没有 clear 方法，需要重建
    }
}
