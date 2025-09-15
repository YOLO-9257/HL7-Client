package com.hl7.client.analysis.parser;

/**
 * Java源代码解析异常
 */
public class JavaParseException extends Exception {
    
    public JavaParseException(String message) {
        super(message);
    }
    
    public JavaParseException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public JavaParseException(Throwable cause) {
        super(cause);
    }
}