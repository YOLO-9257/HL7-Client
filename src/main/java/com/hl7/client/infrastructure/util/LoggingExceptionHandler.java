package com.hl7.client.infrastructure.util;

import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 日志异常处理工具类
 * 提供统一的异常日志记录方式
 */
@Slf4j
public class LoggingExceptionHandler {

    /**
     * 记录异常并执行操作
     *
     * @param operation 需要执行的操作
     * @param context 上下文信息
     * @param <T> 返回值类型
     * @return 操作结果
     * @throws RuntimeException 如果操作失败
     */
    public static <T> T logAndExecute(Supplier<T> operation, String context) {
        try {
            return operation.get();
        } catch (Exception e) {
            log.error("操作失败 - {}: {}", context, e.getMessage(), e);
            throw wrapException(e);
        }
    }

    /**
     * 记录异常并执行操作，返回默认值
     *
     * @param operation 需要执行的操作
     * @param defaultValue 默认值
     * @param context 上下文信息
     * @param <T> 返回值类型
     * @return 操作结果或默认值
     */
    public static <T> T logAndExecuteWithDefault(Supplier<T> operation, T defaultValue, String context) {
        try {
            return operation.get();
        } catch (Exception e) {
            log.error("操作失败 - {}: {}", context, e.getMessage(), e);
            return defaultValue;
        }
    }

    /**
     * 记录异常并执行操作，无返回值
     *
     * @param operation 需要执行的操作
     * @param context 上下文信息
     */
    public static void logAndExecuteVoid(Runnable operation, String context) {
        try {
            operation.run();
        } catch (Exception e) {
            log.error("操作失败 - {}: {}", context, e.getMessage(), e);
            throw wrapException(e);
        }
    }

    /**
     * 记录异常并执行操作，无返回值，不抛出异常
     *
     * @param operation 需要执行的操作
     * @param context 上下文信息
     */
    public static void logAndExecuteQuietly(Runnable operation, String context) {
        try {
            operation.run();
        } catch (Exception e) {
            log.error("操作失败 - {}: {}", context, e.getMessage(), e);
        }
    }

    /**
     * 记录异常并执行操作，带参数
     *
     * @param operation 需要执行的操作
     * @param param 参数
     * @param context 上下文信息
     * @param <T> 参数类型
     * @param <R> 返回值类型
     * @return 操作结果
     * @throws RuntimeException 如果操作失败
     */
    public static <T, R> R logAndExecuteWithParam(Function<T, R> operation, T param, String context) {
        try {
            return operation.apply(param);
        } catch (Exception e) {
            log.error("操作失败 - {} - 参数: {}: {}", context, param, e.getMessage(), e);
            throw wrapException(e);
        }
    }

    /**
     * 记录异常并执行操作，带参数，无返回值
     *
     * @param operation 需要执行的操作
     * @param param 参数
     * @param context 上下文信息
     * @param <T> 参数类型
     */
    public static <T> void logAndExecuteVoidWithParam(Consumer<T> operation, T param, String context) {
        try {
            operation.accept(param);
        } catch (Exception e) {
            log.error("操作失败 - {} - 参数: {}: {}", context, param, e.getMessage(), e);
            throw wrapException(e);
        }
    }

    /**
     * 包装异常，保持运行时异常不变，将检查异常包装为RuntimeException
     *
     * @param e 原始异常
     * @return 包装后的异常
     */
    private static RuntimeException wrapException(Exception e) {
        if (e instanceof RuntimeException) {
            return (RuntimeException) e;
        }
        return new RuntimeException("操作失败", e);
    }
}