package com.hl7.client.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 设备状态枚举
 */
public enum DeviceStatus {
    /** 已连接 */
    CONNECTED,

    /** 未连接 */
    DISCONNECTED,

    /** 错误状态 */
    ERROR;

    /**
     * 获取枚举的字符串值（用于JSON序列化）
     *
     * @return 枚举名称
     */
    @JsonValue
    public String getValue() {
        return this.name();
    }

    /**
     * 将字符串转换为状态枚举（用于JSON反序列化）
     *
     * @param status 状态字符串
     * @return 状态枚举
     */
    @JsonCreator
    public static DeviceStatus fromString(String status) {
        if (status == null) {
            return DISCONNECTED;
        }

        try {
            return DeviceStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DISCONNECTED;
        }
    }
}
