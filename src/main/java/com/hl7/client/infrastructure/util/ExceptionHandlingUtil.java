package com.hl7.client.infrastructure.util;

import com.hl7.client.infrastructure.exception.CommunicationException;
import com.hl7.client.infrastructure.exception.ConfigurationException;
import com.hl7.client.infrastructure.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 异常处理工具类
 * 提供统一的异常处理策略，包括重试、日志记录和异常转换
 */
@Slf4j
public class ExceptionHandlingUtil {

    /**
     * 使用重试机制执行操作
     *
     * @param operation 需要执行的操作
     * @param maxRetries 最大重试次数
     * @param initialDelayMs 初始延迟（毫秒）
     * @param <T> 返回值类型
     * @return 操作结果
     * @throws Exception 如果重试后仍然失败
     */
    public static <T> T withRetry(Callable<T> operation, int maxRetries, long initialDelayMs) throws Exception {
        int retries = 0;
        long delayMs = initialDelayMs;
        Exception lastException = null;

        while (retries <= maxRetries) {
            try {
                return operation.call();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw e;
            } catch (Exception e) {
                lastException = e;
                retries++;

                if (retries > maxRetries) {
                    break;
                }

                // 计算下次重试延迟：基础延迟 * 2^重试次数 + 随机抖动
                delayMs = (long) (initialDelayMs * Math.pow(2, retries - 1))
                    + (long) (Math.random() * initialDelayMs * 0.1);

                // 最大延迟不超过30秒
                delayMs = Math.min(delayMs, 30000);

                log.warn("操作失败，将在 {}ms 后进行第 {} 次重试. 错误: {}",
                        delayMs, retries, e.getMessage());

                try {
                    TimeUnit.MILLISECONDS.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw ie;
                }
            }
        }

        throw new CommunicationException("RETRY_FAILED",
                String.format("操作在重试 %d 次后仍然失败", maxRetries), lastException);
    }

    /**
     * 处理连接异常
     *
     * @param endpoint 连接端点
     * @param e 异常
     * @return 包装后的CommunicationException
     */
    public static CommunicationException handleConnectionException(String endpoint, Exception e) {
        log.error("连接到 {} 失败: {}", endpoint, e.getMessage());
        return new CommunicationException("CONNECTION_ERROR",
                String.format("连接到 %s 失败: %s", endpoint, e.getMessage()), e);
    }

    /**
     * 处理超时异常
     *
     * @param endpoint 连接端点
     * @param timeoutMs 超时时间（毫秒）
     * @param e 异常
     * @return 包装后的CommunicationException
     */
    public static CommunicationException handleTimeoutException(String endpoint, long timeoutMs, Exception e) {
        log.error("连接到 {} 超时 ({}ms): {}", endpoint, timeoutMs, e.getMessage());
        return new CommunicationException("TIMEOUT_ERROR",
                String.format("连接到 %s 超时 (%dms): %s", endpoint, timeoutMs, e.getMessage()), e);
    }

    /**
     * 处理协议异常
     *
     * @param protocol 协议名称
     * @param e 异常
     * @return 包装后的CommunicationException
     */
    public static CommunicationException handleProtocolException(String protocol, Exception e) {
        log.error("{} 协议错误: {}", protocol, e.getMessage());
        return new CommunicationException("PROTOCOL_ERROR",
                String.format("%s 协议错误: %s", protocol, e.getMessage()), e);
    }

    /**
     * 处理配置异常
     *
     * @param configName 配置名称
     * @param configValue 配置值
     * @param e 异常
     * @return 包装后的ConfigurationException
     */
    public static ConfigurationException handleConfigException(String configName, String configValue, Exception e) {
        log.error("配置 {} = {} 无效: {}", configName, configValue, e.getMessage());
        return new ConfigurationException("CONFIG_ERROR",
                String.format("配置 %s = %s 无效: %s", configName, configValue, e.getMessage()), e);
    }

    /**
     * 处理验证异常
     *
     * @param fieldName 字段名称
     * @param fieldValue 字段值
     * @param message 错误消息
     * @return 包装后的ValidationException
     */
    public static ValidationException handleValidationException(String fieldName, Object fieldValue, String message) {
        log.error("验证失败 - {}: {} - {}", fieldName, fieldValue, message);
        return new ValidationException(fieldName, fieldValue,
                String.format("验证失败 - %s: %s - %s", fieldName, fieldValue, message));
    }

    /**
     * 安全执行操作，将检查异常转换为运行时异常
     *
     * @param operation 需要执行的操作
     * @param <T> 返回值类型
     * @return 操作结果
     */
    public static <T> T unchecked(Callable<T> operation) {
        try {
            return operation.call();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Checked exception wrapped in RuntimeException", e);
        }
    }

    /**
     * 记录异常并返回默认值
     *
     * @param operation 需要执行的操作
     * @param defaultValue 默认值
     * @param errorMessage 错误消息
     * @param <T> 返回值类型
     * @return 操作结果或默认值
     */
    public static <T> T logAndReturn(Supplier<T> operation, T defaultValue, String errorMessage) {
        try {
            return operation.get();
        } catch (Exception e) {
            log.error("{}: {}", errorMessage, e.getMessage());
            return defaultValue;
        }
    }

    /**
     * 记录异常并重新抛出
     *
     * @param operation 需要执行的操作
     * @param errorMessage 错误消息
     * @param <T> 返回值类型
     * @return 操作结果
     * @throws RuntimeException 如果操作失败
     */
    public static <T> T logAndRethrow(Supplier<T> operation, String errorMessage) {
        try {
            return operation.get();
        } catch (Exception e) {
            log.error("{}: {}", errorMessage, e.getMessage());
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException(errorMessage, e);
        }
    }
}
