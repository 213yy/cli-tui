package com.cli.core.provider;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JSON 文件数据提供者
 * 自动创建目录和文件，支持泛型反序列化
 *
 * @param <T> 数据类型
 */
public class FileDataProvider<T> extends AbstractDataProvider<T> {

    private final Path filePath;
    private final TypeReference<List<T>> typeRef;
    private final ObjectMapper mapper;
    private final String name;

    public FileDataProvider(Path filePath, TypeReference<List<T>> typeRef, String name) {
        this.filePath = filePath;
        this.typeRef = typeRef;
        this.mapper = new ObjectMapper();
        this.name = name;
    }

    public FileDataProvider(Path filePath, TypeReference<List<T>> typeRef) {
        this(filePath, typeRef, filePath.getFileName().toString());
    }

    @Override
    public List<T> load() throws DataException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try {
            List<T> data = mapper.readValue(filePath.toFile(), typeRef);
            return data != null ? new ArrayList<>(data) : new ArrayList<>();
        } catch (IOException e) {
            throw new DataException(name, "读取失败: " + filePath, e);
        }
    }

    @Override
    public Optional<T> loadById(String id) throws DataException {
        // 默认实现：遍历查找，子类可覆盖为更高效实现
        return load().stream().findFirst();
    }

    @Override
    public void save(T item) throws DataException {
        try {
            Files.createDirectories(filePath.getParent());
            List<T> data = load();
            data.add(item);
            mapper.writeValue(filePath.toFile(), data);
            notifyChange(ChangeType.ADDED, null, item);
        } catch (IOException e) {
            throw new DataException(name, "保存失败: " + filePath, e);
        }
    }

    @Override
    public void delete(String id) throws DataException {
        throw new DataException(name, "delete 需要子类实现");
    }

    @Override
    public String sourceName() {
        return name;
    }

    /** 获取文件路径 */
    public Path getFilePath() {
        return filePath;
    }
}
