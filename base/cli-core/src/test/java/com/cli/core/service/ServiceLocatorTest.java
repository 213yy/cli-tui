package com.cli.core.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServiceLocatorTest {

    @BeforeEach
    void setUp() {
        ServiceLocator.clear();
    }

    @AfterEach
    void tearDown() {
        ServiceLocator.clear();
    }

    @Test
    void registerAndGetSingleton() {
        ServiceLocator.register(String.class, "hello");
        assertEquals("hello", ServiceLocator.get(String.class));
    }

    @Test
    void tryGetReturnsEmptyWhenNotRegistered() {
        assertTrue(ServiceLocator.tryGet(Integer.class).isEmpty());
    }

    @Test
    void getThrowsWhenNotRegistered() {
        assertThrows(ServiceNotFoundException.class, () -> ServiceLocator.get(Integer.class));
    }

    @Test
    void getOrDefaultReturnsDefault() {
        assertEquals(42, ServiceLocator.getOrDefault(Integer.class, 42));
    }

    @Test
    void registerFactory() {
        ServiceLocator.registerFactory(StringBuilder.class, StringBuilder::new);
        var sb1 = ServiceLocator.get(StringBuilder.class);
        var sb2 = ServiceLocator.get(StringBuilder.class);
        assertNotSame(sb1, sb2); // 每次创建新实例
    }

    @Test
    void isRegistered() {
        assertFalse(ServiceLocator.isRegistered(String.class));
        ServiceLocator.register(String.class, "test");
        assertTrue(ServiceLocator.isRegistered(String.class));
    }

    @Test
    void unregister() {
        ServiceLocator.register(String.class, "test");
        assertTrue(ServiceLocator.isRegistered(String.class));
        ServiceLocator.unregister(String.class);
        assertFalse(ServiceLocator.isRegistered(String.class));
    }
}
