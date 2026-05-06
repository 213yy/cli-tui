package com.cli.core.plugin;

/**
 * 状态栏贡献者扩展点
 * 插件可实现此接口，向主应用提供状态栏额外内容
 */
public interface StatusContributor {

    /** 返回要在状态栏显示的内容（建议简短，不超过 20 字符） */
    String statusText();
}
