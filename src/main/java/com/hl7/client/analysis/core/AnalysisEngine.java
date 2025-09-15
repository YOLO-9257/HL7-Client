package com.hl7.client.analysis.core;

import com.hl7.client.analysis.model.AnalysisResult;
import com.hl7.client.analysis.model.ProjectInfo;
import com.hl7.client.analysis.config.AnalysisConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

/**
 * 核心分析引擎
 * 负责协调各种分析器的执行和结果汇总
 */
@Component
public class AnalysisEngine {
    
    private static final Logger logger = LoggerFactory.getLogger(AnalysisEngine.class);
    
    private final ProjectScanner projectScanner;
    private final AnalysisConfiguration configuration;
    private final List<Analyzer> analyzers;
    
    public AnalysisEngine(ProjectScanner projectScanner, 
                         AnalysisConfiguration configuration,
                         List<Analyzer> analyzers) {
        this.projectScanner = projectScanner;
        this.configuration = configuration;
        this.analyzers = analyzers;
    }
    
    /**
     * 执行完整的项目分析
     * @param projectPath 项目路径
     * @return 分析结果
     */
    public AnalysisResult analyzeProject(Path projectPath) {
        logger.info("开始分析项目: {}", projectPath);
        
        try {
            // 扫描项目结构
            ProjectInfo projectInfo = projectScanner.scanProject(projectPath);
            
            // 创建分析结果容器
            AnalysisResult.Builder resultBuilder = AnalysisResult.builder()
                    .projectInfo(projectInfo)
                    .analysisTime(System.currentTimeMillis());
            
            // 执行各种分析器
            for (Analyzer analyzer : analyzers) {
                if (configuration.isAnalyzerEnabled(analyzer.getType())) {
                    logger.info("执行分析器: {}", analyzer.getType());
                    analyzer.analyze(projectInfo, resultBuilder);
                }
            }
            
            AnalysisResult result = resultBuilder.build();
            logger.info("项目分析完成，发现 {} 个问题", result.getTotalIssues());
            
            return result;
            
        } catch (Exception e) {
            logger.error("项目分析失败", e);
            throw new AnalysisException("项目分析失败: " + e.getMessage(), e);
        }
    }
}