package com.hl7.client.infrastructure.exception;

/**
 * 配置异常
 * 当配置参数无效或缺失时抛出
 */
public class ConfigurationException extends RuntimeException {

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }

    public ConfigurationException(String code, String message) {
        super(message);
    }

    public ConfigurationException(String code, String message, Throwable cause) {
        super(message, cause);
    }
}
