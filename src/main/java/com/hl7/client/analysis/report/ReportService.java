package com.hl7.client.analysis.report;

import com.hl7.client.analysis.config.AnalysisConfiguration;
import com.hl7.client.analysis.model.AnalysisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 报告服务
 * 管理报告生成器并协调报告生成过程
 */
@Service
public class ReportService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    
    private final List<ReportGenerator> reportGenerators;
    private final AnalysisConfiguration configuration;
    
    public ReportService(List<ReportGenerator> reportGenerators, 
                        AnalysisConfiguration configuration) {
        this.reportGenerators = reportGenerators;
        this.configuration = configuration;
    }
    
    /**
     * 生成所有配置的报告格式
     * @param result 分析结果
     * @return 生成的报告文件路径列表
     */
    public List<Path> generateReports(AnalysisResult result) {
        List<Path> generatedReports = new ArrayList<>();
        Path outputPath = Paths.get(configuration.getOutput().getOutputPath());
        
        for (ReportGenerator generator : reportGenerators) {
            try {
                if (shouldGenerateReport(generator.getFormat())) {
                    Path reportFile = generator.generateReport(result, outputPath);
                    generatedReports.add(reportFile);
                    logger.info("已生成{}报告: {}", generator.getFormat().getDescription(), reportFile);
                }
            } catch (Exception e) {
                logger.error("生成{}报告失败", generator.getFormat().getDescription(), e);
            }
        }
        
        return generatedReports;
    }
    
    /**
     * 生成指定格式的报告
     * @param result 分析结果
     * @param format 报告格式
     * @return 生成的报告文件路径
     */
    public Path generateReport(AnalysisResult result, ReportGenerator.ReportFormat format) {
        Path outputPath = Paths.get(configuration.getOutput().getOutputPath());
        
        for (ReportGenerator generator : reportGenerators) {
            if (generator.getFormat() == format) {
                return generator.generateReport(result, outputPath);
            }
        }
        
        throw new ReportGenerationException("未找到支持格式 " + format + " 的报告生成器");
    }
    
    /**
     * 检查是否应该生成指定格式的报告
     */
    private boolean shouldGenerateReport(ReportGenerator.ReportFormat format) {
        switch (format) {
            case HTML:
                return configuration.getOutput().isGenerateHtmlReport();
            case JSON:
                return configuration.getOutput().isGenerateJsonReport();
            default:
                return true;
        }
    }
    
    /**
     * 获取支持的报告格式
     * @return 支持的报告格式列表
     */
    public List<ReportGenerator.ReportFormat> getSupportedFormats() {
        List<ReportGenerator.ReportFormat> formats = new ArrayList<>();
        for (ReportGenerator generator : reportGenerators) {
            formats.add(generator.getFormat());
        }
        return formats;
    }
}