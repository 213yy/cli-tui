package com.cli.core.service;

/**
 * 服务未注册异常
 */
public class ServiceNotFoundException extends RuntimeException {

    private final Class<?> serviceType;

    public ServiceNotFoundException(Class<?> serviceType) {
        super("服务未注册: " + serviceType.getName());
        this.serviceType = serviceType;
    }

    public Class<?> getServiceType() {
        return serviceType;
    }
}
