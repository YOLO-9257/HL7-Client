package com.hl7.client.infrastructure.event;

import com.hl7.client.domain.model.Message;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 消息事件基类
 * 用于消息处理过程中的事件通知
 */
@Getter
public abstract class MessageEvent extends ApplicationEvent {

    private final String messageId;
    private final String deviceId;
    private final long eventTimestamp;

    /**
     * 构造函数
     *
     * @param source 事件源
     * @param messageId 消息ID
     * @param deviceId 设备ID
     */
    public MessageEvent(Object source, String messageId, String deviceId) {
        super(source);
        this.messageId = messageId;
        this.deviceId = deviceId;
        this.eventTimestamp = System.currentTimeMillis();
    }

    /**
     * 消息接收事件
     */
    public static class MessageReceivedEvent extends MessageEvent {
        @Getter
        private final Message message;

        public MessageReceivedEvent(Object source, Message message) {
            super(source, message.getId(), message.getDeviceId());
            this.message = message;
        }
    }

    /**
     * 消息处理完成事件
     */
    public static class MessageProcessedEvent extends MessageEvent {
        @Getter
        private final Message message;
        @Getter
        private final boolean success;
        @Getter
        private final String result;

        public MessageProcessedEvent(Object source, Message message, boolean success, String result) {
            super(source, message.getId(), message.getDeviceId());
            this.message = message;
            this.success = success;
            this.result = result;
        }
    }

    /**
     * 消息处理失败事件
     */
    public static class MessageProcessingFailedEvent extends MessageEvent {
        @Getter
        private final Message message;
        @Getter
        private final String errorMessage;
        @Getter
        private final Throwable cause;

        public MessageProcessingFailedEvent(Object source, Message message,
                                          String errorMessage, Throwable cause) {
            super(source, message.getId(), message.getDeviceId());
            this.message = message;
            this.errorMessage = errorMessage;
            this.cause = cause;
        }
    }

    /**
     * 消息队列状态事件
     */
    public static class MessageQueueStatusEvent extends MessageEvent {
        @Getter
        private final int queueSize;
        @Getter
        private final int maxQueueSize;
        @Getter
        private final boolean healthy;

        public MessageQueueStatusEvent(Object source, int queueSize, int maxQueueSize, boolean healthy) {
            super(source, null, null);
            this.queueSize = queueSize;
            this.maxQueueSize = maxQueueSize;
            this.healthy = healthy;
        }
    }
}
