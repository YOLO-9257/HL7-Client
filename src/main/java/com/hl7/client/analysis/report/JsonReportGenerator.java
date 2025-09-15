package com.hl7.client.analysis.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hl7.client.analysis.model.AnalysisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * JSON报告生成器
 * 生成JSON格式的分析报告
 */
@Component
public class JsonReportGenerator implements ReportGenerator {
    
    private static final Logger logger = LoggerFactory.getLogger(JsonReportGenerator.class);
    
    private final ObjectMapper objectMapper;
    
    public JsonReportGenerator() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    
    @Override
    public Path generateReport(AnalysisResult result, Path outputPath) {
        try {
            // 确保输出目录存在
            Files.createDirectories(outputPath.getParent());
            
            // 生成报告文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("analysis-report_%s.json", timestamp);
            Path reportFile = outputPath.getParent().resolve(fileName);
            
            // 创建报告数据
            ReportData reportData = createReportData(result);
            
            // 写入JSON文件
            objectMapper.writeValue(reportFile.toFile(), reportData);
            
            logger.info("JSON报告已生成: {}", reportFile);
            return reportFile;
            
        } catch (IOException e) {
            logger.error("生成JSON报告失败", e);
            throw new ReportGenerationException("生成JSON报告失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public ReportFormat getFormat() {
        return ReportFormat.JSON;
    }
    
    /**
     * 创建报告数据
     */
    private ReportData createReportData(AnalysisResult result) {
        ReportData reportData = new ReportData();
        reportData.setProjectName(result.getProjectInfo().getProjectName());
        reportData.setProjectPath(result.getProjectInfo().getProjectPath().toString());
        reportData.setAnalysisTime(result.getAnalysisTime());
        reportData.setTotalIssues(result.getTotalIssues());
        reportData.setIssues(result.getIssues());
        reportData.setMetrics(result.getMetrics());
        reportData.setAnalyzerResults(result.getAnalyzerResults());
        
        // 统计信息
        ReportData.Statistics statistics = new ReportData.Statistics();
        statistics.setTotalJavaFiles(result.getProjectInfo().getTotalJavaFiles());
        statistics.setTotalLinesOfCode(result.getProjectInfo().getTotalLinesOfCode());
        statistics.setCriticalIssues(result.getIssueCount(com.hl7.client.analysis.model.Issue.Severity.CRITICAL));
        statistics.setHighIssues(result.getIssueCount(com.hl7.client.analysis.model.Issue.Severity.HIGH));
        statistics.setMediumIssues(result.getIssueCount(com.hl7.client.analysis.model.Issue.Severity.MEDIUM));
        statistics.setLowIssues(result.getIssueCount(com.hl7.client.analysis.model.Issue.Severity.LOW));
        reportData.setStatistics(statistics);
        
        return reportData;
    }
}