package com.hl7.client.infrastructure.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * HL7客户端基础异常类
 * 所有业务异常的基类
 */
@Setter
@Getter
public abstract class Hl7ClientException extends Exception {

    private String errorCode;

    public Hl7ClientException(String message) {
        super(message);
    }

    public Hl7ClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public Hl7ClientException(String code, String message) {
        super(message);
        this.errorCode = code;
    }

    public Hl7ClientException(String code, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = code;
    }

}
