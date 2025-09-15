package com.hl7.client.analysis.report;

import com.hl7.client.analysis.model.AnalysisResult;

import java.nio.file.Path;

/**
 * 报告生成器接口
 * 定义报告生成的通用接口
 */
public interface ReportGenerator {
    
    /**
     * 生成报告
     * @param result 分析结果
     * @param outputPath 输出路径
     * @return 生成的报告文件路径
     */
    Path generateReport(AnalysisResult result, Path outputPath);
    
    /**
     * 获取报告格式
     * @return 报告格式
     */
    ReportFormat getFormat();
    
    /**
     * 报告格式枚举
     */
    enum ReportFormat {
        HTML("HTML报告", ".html"),
        JSON("JSON数据", ".json"),
        PDF("PDF报告", ".pdf"),
        CSV("CSV数据", ".csv");
        
        private final String description;
        private final String extension;
        
        ReportFormat(String description, String extension) {
            this.description = description;
            this.extension = extension;
        }
        
        public String getDescription() {
            return description;
        }
        
        public String getExtension() {
            return extension;
        }
    }
}