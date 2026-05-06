package com.cli.core.provider;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 外部命令数据提供者
 * 执行 shell 命令并将 stdout 解析为数据
 *
 * @param <T> 数据类型
 */
public class CommandDataProvider<T> extends AbstractDataProvider<T> {

    private final String[] command;
    private final Function<String, T> parser;
    private final String name;

    public CommandDataProvider(String[] command, Function<String, T> parser, String name) {
        this.command = command;
        this.parser = parser;
        this.name = name;
    }

    public CommandDataProvider(String command, Function<String, T> parser, String name) {
        this(new String[]{"sh", "-c", command}, parser, name);
    }

    @Override
    public List<T> load() throws DataException {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            List<T> results;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                results = reader.lines()
                    .map(parser)
                    .collect(Collectors.toList());
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new DataException(name, "命令退出码: " + exitCode);
            }
            return results;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new DataException(name, "命令执行失败", e);
        }
    }

    @Override
    public Optional<T> loadById(String id) throws DataException {
        return load().stream().findFirst();
    }

    @Override
    public void save(T item) throws DataException {
        throw new DataException(name, "命令数据源不支持写入");
    }

    @Override
    public void delete(String id) throws DataException {
        throw new DataException(name, "命令数据源不支持删除");
    }

    @Override
    public String sourceName() {
        return name;
    }
}
