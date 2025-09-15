package com.hl7.client.infrastructure.util;

import com.hl7.client.infrastructure.exception.CommunicationException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/**
 * 通信异常处理工具类
 * 专门用于处理网络、串口和文件通信中的异常
 */
@Slf4j
public class CommunicationExceptionHandler {

    /**
     * 处理网络连接异常
     *
     * @param host 主机地址
     * @param port 端口
     * @param e 异常
     * @return 包装后的CommunicationException
     */
    public static CommunicationException handleNetworkException(String host, int port, Exception e) {
        String endpoint = host + ":" + port;

        if (e instanceof ConnectException) {
            return new CommunicationException("NET_CONNECT_ERROR",
                    String.format("无法连接到服务器 %s: %s", endpoint, e.getMessage()), e);
        } else if (e instanceof SocketTimeoutException) {
            return new CommunicationException("NET_TIMEOUT_ERROR",
                    String.format("连接服务器 %s 超时: %s", endpoint, e.getMessage()), e);
        } else if (e instanceof UnknownHostException) {
            return new CommunicationException("NET_HOST_ERROR",
                    String.format("无法解析主机名 %s: %s", host, e.getMessage()), e);
        } else if (e instanceof SocketException) {
            return new CommunicationException("NET_SOCKET_ERROR",
                    String.format("套接字错误 %s: %s", endpoint, e.getMessage()), e);
        } else {
            return new CommunicationException("NET_UNKNOWN_ERROR",
                    String.format("网络通信错误 %s: %s", endpoint, e.getMessage()), e);
        }
    }

    /**
     * 处理串口通信异常
     *
     * @param portName 串口名称
     * @param e 异常
     * @return 包装后的CommunicationException
     */
    public static CommunicationException handleSerialPortException(String portName, Exception e) {
        if (e instanceof IOException) {
            return new CommunicationException("SERIAL_IO_ERROR",
                    String.format("串口 %s IO错误: %s", portName, e.getMessage()), e);
        } else if (e instanceof TimeoutException) {
            return new CommunicationException("SERIAL_TIMEOUT_ERROR",
                    String.format("串口 %s 操作超时: %s", portName, e.getMessage()), e);
        } else {
            return new CommunicationException("SERIAL_ERROR",
                    String.format("串口 %s 通信错误: %s", portName, e.getMessage()), e);
        }
    }

    /**
     * 处理文件操作异常
     *
     * @param filePath 文件路径
     * @param operation 操作名称（如"读取"、"写入"）
     * @param e 异常
     * @return 包装后的CommunicationException
     */
    public static CommunicationException handleFileException(String filePath, String operation, Exception e) {
        if (e instanceof IOException) {
            return new CommunicationException("FILE_IO_ERROR",
                    String.format("文件 %s %s 错误: %s", filePath, operation, e.getMessage()), e);
        } else {
            return new CommunicationException("FILE_ERROR",
                    String.format("文件 %s %s 未知错误: %s", filePath, operation, e.getMessage()), e);
        }
    }

    /**
     * 使用重试机制执行网络操作
     *
     * @param operation 需要执行的操作
     * @param host 主机地址
     * @param port 端口
     * @param maxRetries 最大重试次数
     * @param initialDelayMs 初始延迟（毫秒）
     * @param <T> 返回值类型
     * @return 操作结果
     * @throws CommunicationException 如果重试后仍然失败
     */
    public static <T> T withNetworkRetry(Supplier<T> operation, String host, int port,
                                        int maxRetries, long initialDelayMs) throws CommunicationException {
        try {
            return ExceptionHandlingUtil.withRetry(() -> operation.get(), maxRetries, initialDelayMs);
        } catch (Exception e) {
            throw handleNetworkException(host, port, e);
        }
    }

    /**
     * 使用重试机制执行串口操作
     *
     * @param operation 需要执行的操作
     * @param portName 串口名称
     * @param maxRetries 最大重试次数
     * @param initialDelayMs 初始延迟（毫秒）
     * @param <T> 返回值类型
     * @return 操作结果
     * @throws CommunicationException 如果重试后仍然失败
     */
    public static <T> T withSerialPortRetry(Supplier<T> operation, String portName,
                                           int maxRetries, long initialDelayMs) throws CommunicationException {
        try {
            return ExceptionHandlingUtil.withRetry(() -> operation.get(), maxRetries, initialDelayMs);
        } catch (Exception e) {
            throw handleSerialPortException(portName, e);
        }
    }

    /**
     * 使用重试机制执行文件操作
     *
     * @param operation 需要执行的操作
     * @param filePath 文件路径
     * @param operationName 操作名称
     * @param maxRetries 最大重试次数
     * @param initialDelayMs 初始延迟（毫秒）
     * @param <T> 返回值类型
     * @return 操作结果
     * @throws CommunicationException 如果重试后仍然失败
     */
    public static <T> T withFileRetry(Supplier<T> operation, String filePath, String operationName,
                                     int maxRetries, long initialDelayMs) throws CommunicationException {
        try {
            return ExceptionHandlingUtil.withRetry(() -> operation.get(), maxRetries, initialDelayMs);
        } catch (Exception e) {
            throw handleFileException(filePath, operationName, e);
        }
    }
}
