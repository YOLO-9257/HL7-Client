package com.hl7.client.infrastructure.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 设备事件基类
 * 用于设备状态变化的事件通知
 */
@Getter
public abstract class DeviceEvent extends ApplicationEvent {

    private final String deviceId;
    private final String deviceName;
    private final long eventTimestamp;

    /**
     * 构造函数
     *
     * @param source 事件源
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     */
    public DeviceEvent(Object source, String deviceId, String deviceName) {
        super(source);
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.eventTimestamp = System.currentTimeMillis();
    }

    /**
     * 设备连接事件
     */
    public static class DeviceConnectedEvent extends DeviceEvent {
        public DeviceConnectedEvent(Object source, String deviceId, String deviceName) {
            super(source, deviceId, deviceName);
        }
    }

    /**
     * 设备断开连接事件
     */
    public static class DeviceDisconnectedEvent extends DeviceEvent {
        public DeviceDisconnectedEvent(Object source, String deviceId, String deviceName) {
            super(source, deviceId, deviceName);
        }
    }

    /**
     * 设备错误事件
     */
    public static class DeviceErrorEvent extends DeviceEvent {
        @Getter
        private final String errorMessage;
        @Getter
        private final Throwable cause;

        public DeviceErrorEvent(Object source, String deviceId, String deviceName,
                               String errorMessage, Throwable cause) {
            super(source, deviceId, deviceName);
            this.errorMessage = errorMessage;
            this.cause = cause;
        }
    }

    /**
     * 设备状态变化事件
     */
    public static class DeviceStatusChangedEvent extends DeviceEvent {
        @Getter
        private final String oldStatus;
        @Getter
        private final String newStatus;

        public DeviceStatusChangedEvent(Object source, String deviceId, String deviceName,
                                       String oldStatus, String newStatus) {
            super(source, deviceId, deviceName);
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
        }
    }
}
