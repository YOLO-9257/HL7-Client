package com.hl7.client.infrastructure.exception;

/**
 * 消息解析异常
 * 当消息解析过程中发生错误时抛出
 */
public class MessageParsingException extends RuntimeException {
    
    private final String messageId;
    private final String messageType;
    
    public MessageParsingException(String messageId, String messageType, String message) {
        super(message);
        this.messageId = messageId;
        this.messageType = messageType;
    }
    
    public MessageParsingException(String messageId, String messageType, String message, Throwable cause) {
        super(message, cause);
        this.messageId = messageId;
        this.messageType = messageType;
    }
    
    public String getMessageId() {
        return messageId;
    }
    
    public String getMessageType() {
        return messageType;
    }
}