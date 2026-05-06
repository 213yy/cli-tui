package com.cli.core.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件系统工具类
 */
public final class FsUtils {

    private static final long MAX_FILE_SIZE = 128 * 1024 * 1024; // 128MB

    private FsUtils() {}

    /**
     * 读取会话文件（带大小限制）
     */
    public static String readSessionFile(String path) throws IOException {
        Path filePath = Paths.get(path).toAbsolutePath();

        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + path);
        }

        if (!Files.isRegularFile(filePath)) {
            throw new IOException("Not a regular file: " + path);
        }

        long fileSize = Files.size(filePath);
        if (fileSize > MAX_FILE_SIZE) {
            throw new IOException("File too large: " + path + " (" + fileSize + " bytes)");
        }

        return Files.readString(filePath);
    }

    /**
     * 获取文件最后修改时间（毫秒）
     */
    public static long getFileModifiedTimeMs(String path) {
        try {
            Path filePath = Paths.get(path).toAbsolutePath();
            return Files.getLastModifiedTime(filePath).toMillis();
        } catch (IOException e) {
            return 0;
        }
    }

    /**
     * 检查文件是否存在
     */
    public static boolean exists(String path) {
        return Files.exists(Paths.get(path));
    }

    /**
     * 检查是否是目录
     */
    public static boolean isDirectory(String path) {
        return Files.isDirectory(Paths.get(path));
    }

    /**
     * 获取文件大小（字节）
     */
    public static long size(String path) {
        try {
            return Files.size(Paths.get(path));
        } catch (IOException e) {
            return 0;
        }
    }
}
