package com.cli.core.util;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Bash 命令提取工具
 */
public final class BashUtils {

    private static final Pattern COMMAND_PATTERN = Pattern.compile("^\\s*([a-zA-Z][a-zA-Z0-9_-]*)");
    private static final Set<String> COMMON_COMMANDS = new HashSet<>();

    static {
        // 常见命令
        COMMON_COMMANDS.add("ls");
        COMMON_COMMANDS.add("cd");
        COMMON_COMMANDS.add("pwd");
        COMMON_COMMANDS.add("mkdir");
        COMMON_COMMANDS.add("rm");
        COMMON_COMMANDS.add("cp");
        COMMON_COMMANDS.add("mv");
        COMMON_COMMANDS.add("cat");
        COMMON_COMMANDS.add("grep");
        COMMON_COMMANDS.add("find");
        COMMON_COMMANDS.add("git");
        COMMON_COMMANDS.add("npm");
        COMMON_COMMANDS.add("pnpm");
        COMMON_COMMANDS.add("yarn");
        COMMON_COMMANDS.add("docker");
        COMMON_COMMANDS.add("kubectl");
        COMMON_COMMANDS.add("curl");
        COMMON_COMMANDS.add("wget");
        COMMON_COMMANDS.add("make");
        COMMON_COMMANDS.add("cmake");
        COMMON_COMMANDS.add("gcc");
        COMMON_COMMANDS.add("java");
        COMMON_COMMANDS.add("python");
        COMMON_COMMANDS.add("node");
        COMMON_COMMANDS.add("go");
        COMMON_COMMANDS.add("rustc");
        COMMON_COMMANDS.add("cargo");
    }

    private BashUtils() {}

    /**
     * 从复杂命令中提取基础命令名
     * 例如: "git checkout -b feature" -> "git"
     */
    public static String extractBaseCommand(String command) {
        if (command == null || command.isBlank()) {
            return "";
        }

        String trimmed = command.trim();

        // 处理管道和重定向
        int pipeIndex = trimmed.indexOf('|');
        if (pipeIndex > 0) {
            trimmed = trimmed.substring(0, pipeIndex).trim();
        }

        // 处理 sudo
        if (trimmed.startsWith("sudo ")) {
            trimmed = trimmed.substring(5).trim();
        }

        // 处理 && 和 ||
        int andIndex = trimmed.indexOf("&&");
        if (andIndex > 0) {
            trimmed = trimmed.substring(0, andIndex).trim();
        }

        // 提取第一个单词作为命令
        var matcher = COMMAND_PATTERN.matcher(trimmed);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }

    /**
     * 检查是否是需要关注的命令
     */
    public static boolean isInteresting(String command) {
        String base = extractBaseCommand(command);
        return COMMON_COMMANDS.contains(base);
    }

    /**
     * 统计命令出现次数
     */
    public static int countOccurrences(String[] commands, String baseCommand) {
        int count = 0;
        for (String cmd : commands) {
            if (baseCommand.equals(extractBaseCommand(cmd))) {
                count++;
            }
        }
        return count;
    }
}
