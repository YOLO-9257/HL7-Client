package com.hl7.client.infrastructure.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * 事件发布服务
 * 提供统一的事件发布接口，解耦组件间的直接依赖
 */
@Slf4j
@Service
public class EventPublisherService {

    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public EventPublisherService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * 发布设备连接事件
     *
     * @param source 事件源
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     */
    public void publishDeviceConnected(Object source, String deviceId, String deviceName) {
        DeviceEvent.DeviceConnectedEvent event = new DeviceEvent.DeviceConnectedEvent(source, deviceId, deviceName);
        eventPublisher.publishEvent(event);
        log.debug("发布设备连接事件: deviceId={}, deviceName={}", deviceId, deviceName);
    }

    /**
     * 发布设备断开连接事件
     *
     * @param source 事件源
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     */
    public void publishDeviceDisconnected(Object source, String deviceId, String deviceName) {
        DeviceEvent.DeviceDisconnectedEvent event = new DeviceEvent.DeviceDisconnectedEvent(source, deviceId, deviceName);
        eventPublisher.publishEvent(event);
        log.debug("发布设备断开连接事件: deviceId={}, deviceName={}", deviceId, deviceName);
    }

    /**
     * 发布设备错误事件
     *
     * @param source 事件源
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     * @param errorMessage 错误消息
     * @param cause 异常原因
     */
    public void publishDeviceError(Object source, String deviceId, String deviceName,
                                  String errorMessage, Throwable cause) {
        DeviceEvent.DeviceErrorEvent event = new DeviceEvent.DeviceErrorEvent(
            source, deviceId, deviceName, errorMessage, cause);
        eventPublisher.publishEvent(event);
        log.debug("发布设备错误事件: deviceId={}, error={}", deviceId, errorMessage);
    }

    /**
     * 发布设备状态变化事件
     *
     * @param source 事件源
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     * @param oldStatus 旧状态
     * @param newStatus 新状态
     */
    public void publishDeviceStatusChanged(Object source, String deviceId, String deviceName,
                                          String oldStatus, String newStatus) {
        DeviceEvent.DeviceStatusChangedEvent event = new DeviceEvent.DeviceStatusChangedEvent(
            source, deviceId, deviceName, oldStatus, newStatus);
        eventPublisher.publishEvent(event);
        log.debug("发布设备状态变化事件: deviceId={}, {} -> {}", deviceId, oldStatus, newStatus);
    }


}
