package com.hl7.client.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 网络配置类
 *
 * <p>管理网络通信相关的配置参数，支持通过application.properties文件进行配置。
 * 所有配置项都有合理的默认值，可以根据实际需求进行调整。</p>
 *
 * <h3>配置示例：</h3>
 * <pre>
 * # 网络配置
 * hl7.network.connect-timeout-ms=5000
 * hl7.network.max-retries=3
 * hl7.network.retry-interval-ms=1000
 * hl7.network.read-timeout-ms=30000
 * hl7.network.write-timeout-ms=10000
 * hl7.network.tcp-no-delay=true
 * hl7.network.keep-alive=true
 * hl7.network.receive-buffer-size=65536
 * hl7.network.send-buffer-size=65536
 * hl7.network.connection-pool-size=10
 * hl7.network.heartbeat-interval-ms=30000
 * hl7.network.heartbeat-enabled=true
 * hl7.network.max-idle-time-ms=300000
 * </pre>
 *
 * @author HL7-Client
 * @version 1.0
 * @since 1.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "hl7.network")
public class NetworkConfig {

    /**
     * 连接超时时间（毫秒）
     */
    private int connectTimeoutMs = 5000;

    /**
     * 最大重试次数
     */
    private int maxRetries = 3;

    /**
     * 重试间隔时间（毫秒）
     */
    private int retryIntervalMs = 1000;

    /**
     * 读取超时时间（毫秒）
     */
    private int readTimeoutMs = 30000;

    /**
     * 写入超时时间（毫秒）
     */
    private int writeTimeoutMs = 10000;

    /**
     * 是否启用TCP_NODELAY
     */
    private boolean tcpNoDelay = true;

    /**
     * 是否启用SO_KEEPALIVE
     */
    private boolean keepAlive = true;

    /**
     * 接收缓冲区大小
     */
    private int receiveBufferSize = 65536;

    /**
     * 发送缓冲区大小
     */
    private int sendBufferSize = 65536;

    /**
     * 连接池大小
     */
    private int connectionPoolSize = 10;

    /**
     * 心跳间隔时间（毫秒）
     */
    private int heartbeatIntervalMs = 30000;

    /**
     * 是否启用心跳检测
     */
    private boolean heartbeatEnabled = true;

    /**
     * 最大空闲时间（毫秒）
     */
    private int maxIdleTimeMs = 300000;

    /**
     * 验证配置参数的有效性
     */
    public void validate() {
        if (connectTimeoutMs <= 0) {
            throw new IllegalArgumentException("连接超时时间必须大于0");
        }
        if (maxRetries < 0) {
            throw new IllegalArgumentException("最大重试次数不能小于0");
        }
        if (retryIntervalMs <= 0) {
            throw new IllegalArgumentException("重试间隔时间必须大于0");
        }
        if (readTimeoutMs <= 0) {
            throw new IllegalArgumentException("读取超时时间必须大于0");
        }
        if (writeTimeoutMs <= 0) {
            throw new IllegalArgumentException("写入超时时间必须大于0");
        }
        if (receiveBufferSize <= 0) {
            throw new IllegalArgumentException("接收缓冲区大小必须大于0");
        }
        if (sendBufferSize <= 0) {
            throw new IllegalArgumentException("发送缓冲区大小必须大于0");
        }
        if (connectionPoolSize <= 0) {
            throw new IllegalArgumentException("连接池大小必须大于0");
        }
        if (heartbeatIntervalMs <= 0) {
            throw new IllegalArgumentException("心跳间隔时间必须大于0");
        }
        if (maxIdleTimeMs <= 0) {
            throw new IllegalArgumentException("最大空闲时间必须大于0");
        }
    }

    /**
     * 获取配置摘要信息
     *
     * @return 配置摘要
     */
    public String getConfigSummary() {
        return String.format(
            "NetworkConfig{connectTimeout=%dms, maxRetries=%d, retryInterval=%dms, " +
            "readTimeout=%dms, writeTimeout=%dms, tcpNoDelay=%s, keepAlive=%s, " +
            "receiveBuffer=%d, sendBuffer=%d, connectionPool=%d, heartbeat=%s}",
            connectTimeoutMs, maxRetries, retryIntervalMs, readTimeoutMs, writeTimeoutMs,
            tcpNoDelay, keepAlive, receiveBufferSize, sendBufferSize, connectionPoolSize,
            heartbeatEnabled ? heartbeatIntervalMs + "ms" : "disabled"
        );
    }
}
