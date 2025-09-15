package com.hl7.client.analysis.core;

/**
 * 分析异常
 * 用于封装分析过程中发生的各种异常
 */
public class AnalysisException extends RuntimeException {
    
    public AnalysisException(String message) {
        super(message);
    }
    
    public AnalysisException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public AnalysisException(Throwable cause) {
        super(cause);
    }
}