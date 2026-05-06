package com.cli.core.provider;

import com.cli.core.api.Provider;
import com.cli.core.api.Registry;
import com.cli.core.model.SessionSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 提供者注册表实现
 */
public class ProviderRegistry implements Registry {

    private static final ProviderRegistry INSTANCE = new ProviderRegistry();

    private final Map<String, Provider> providers = new ConcurrentHashMap<>();

    private ProviderRegistry() {}

    public static ProviderRegistry getInstance() {
        return INSTANCE;
    }

    public static List<Provider> getAllProviders() {
        return INSTANCE.getAll();
    }

    @Override
    public void register(Provider provider) {
        if (provider != null && provider.name() != null) {
            providers.put(provider.name(), provider);
        }
    }

    @Override
    public List<Provider> getAll() {
        return new ArrayList<>(providers.values());
    }

    @Override
    public Optional<Provider> get(String name) {
        return Optional.ofNullable(providers.get(name));
    }

    @Override
    public List<Provider> getByType(Provider.Type type) {
        return providers.values().stream()
                .filter(p -> p.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public List<SessionSource> discoverAll(String filter) {
        List<SessionSource> result = new ArrayList<>();
        for (Provider p : providers.values()) {
            if (filter == null || filter.equals("all") || p.name().equals(filter)) {
                try {
                    result.addAll(p.discoverSessions());
                } catch (Exception ignored) {
                    // 忽略单个provider的错误
                }
            }
        }
        return result;
    }

    public void clear() {
        providers.clear();
    }
}
