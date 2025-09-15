package com.hl7.client.analysis.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * 分析日志记录器
 * 提供结构化的日志记录功能
 */
public class AnalysisLogger {
    
    private final Logger logger;
    
    public AnalysisLogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
    }
    
    public AnalysisLogger(String name) {
        this.logger = LoggerFactory.getLogger(name);
    }
    
    /**
     * 记录分析开始
     */
    public void logAnalysisStart(String projectPath, String analyzerType) {
        MDC.put("projectPath", projectPath);
        MDC.put("analyzerType", analyzerType);
        MDC.put("phase", "START");
        logger.info("开始执行分析 - 项目: {}, 分析器: {}", projectPath, analyzerType);
    }
    
    /**
     * 记录分析完成
     */
    public void logAnalysisComplete(String analyzerType, long executionTime, int issueCount) {
        MDC.put("phase", "COMPLETE");
        MDC.put("executionTime", String.valueOf(executionTime));
        MDC.put("issueCount", String.valueOf(issueCount));
        logger.info("分析完成 - 分析器: {}, 耗时: {}ms, 发现问题: {}个", 
                   analyzerType, executionTime, issueCount);
    }
    
    /**
     * 记录分析错误
     */
    public void logAnalysisError(String analyzerType, String errorMessage, Throwable throwable) {
        MDC.put("phase", "ERROR");
        MDC.put("errorMessage", errorMessage);
        logger.error("分析失败 - 分析器: {}, 错误: {}", analyzerType, errorMessage, throwable);
    }
    
    /**
     * 记录文件处理
     */
    public void logFileProcessing(String filePath, String operation) {
        MDC.put("filePath", filePath);
        MDC.put("operation", operation);
        logger.debug("处理文件 - 文件: {}, 操作: {}", filePath, operation);
    }
    
    /**
     * 记录问题发现
     */
    public void logIssueFound(String issueType, String filePath, int lineNumber, String description) {
        MDC.put("issueType", issueType);
        MDC.put("filePath", filePath);
        MDC.put("lineNumber", String.valueOf(lineNumber));
        logger.info("发现问题 - 类型: {}, 文件: {}, 行号: {}, 描述: {}", 
                   issueType, filePath, lineNumber, description);
    }
    
    /**
     * 记录性能指标
     */
    public void logPerformanceMetric(String metricName, Object value) {
        MDC.put("metricName", metricName);
        MDC.put("metricValue", String.valueOf(value));
        logger.info("性能指标 - {}: {}", metricName, value);
    }
    
    /**
     * 记录报告生成
     */
    public void logReportGeneration(String reportType, String outputPath) {
        MDC.put("reportType", reportType);
        MDC.put("outputPath", outputPath);
        logger.info("生成报告 - 类型: {}, 路径: {}", reportType, outputPath);
    }
    
    /**
     * 清理MDC上下文
     */
    public void clearContext() {
        MDC.clear();
    }
    
    /**
     * 设置上下文信息
     */
    public void setContext(String key, String value) {
        MDC.put(key, value);
    }
    
    // 标准日志方法
    public void info(String message, Object... args) {
        logger.info(message, args);
    }
    
    public void debug(String message, Object... args) {
        logger.debug(message, args);
    }
    
    public void warn(String message, Object... args) {
        logger.warn(message, args);
    }
    
    public void error(String message, Object... args) {
        logger.error(message, args);
    }
    
    public void error(String message, Throwable throwable) {
        logger.error(message, throwable);
    }
}