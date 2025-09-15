package com.hl7.client.infrastructure.exception;

/**
 * 通信异常
 * 当网络通信、串口通信或文件操作失败时抛出
 */
public class CommunicationException extends Hl7ClientException {
    
    private int statusCode = -1;
    
    public CommunicationException(String message) {
        super(message);
    }
    
    public CommunicationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public CommunicationException(String code, String message) {
        super(code, message);
    }
    
    public CommunicationException(String code, String message, Throwable cause) {
        super(code, message, cause);
    }
    
    public CommunicationException(String code, String message, int statusCode) {
        super(code, message);
        this.statusCode = statusCode;
    }
    
    public CommunicationException(String code, String message, int statusCode, Throwable cause) {
        super(code, message, cause);
        this.statusCode = statusCode;
    }
    
    public int getStatusCode() {
        return statusCode;
    }
    
    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }
}