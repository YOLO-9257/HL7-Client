package com.hl7.client.analysis.report;

/**
 * 报告生成异常
 * 用于封装报告生成过程中的异常
 */
public class ReportGenerationException extends RuntimeException {
    
    public ReportGenerationException(String message) {
        super(message);
    }
    
    public ReportGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ReportGenerationException(Throwable cause) {
        super(cause);
    }
}