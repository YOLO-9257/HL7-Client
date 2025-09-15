package com.hl7.client.analysis.config;

import com.hl7.client.analysis.core.Analyzer;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 分析配置
 * 管理分析器的启用状态和配置参数
 */
@Component
@ConfigurationProperties(prefix = "analysis")
public class AnalysisConfiguration {
    
    /**
     * 分析器启用状态配置
     */
    private Map<String, Boolean> analyzers = new HashMap<>();
    
    /**
     * 分析器参数配置
     */
    private Map<String, Map<String, Object>> parameters = new HashMap<>();
    
    /**
     * 输出配置
     */
    private OutputConfig output = new OutputConfig();
    
    /**
     * 性能配置
     */
    private PerformanceConfig performance = new PerformanceConfig();
    
    public AnalysisConfiguration() {
        // 默认启用所有分析器
        for (Analyzer.AnalyzerType type : Analyzer.AnalyzerType.values()) {
            analyzers.put(type.name(), true);
        }
    }
    
    /**
     * 检查分析器是否启用
     */
    public boolean isAnalyzerEnabled(Analyzer.AnalyzerType type) {
        return analyzers.getOrDefault(type.name(), true);
    }
    
    /**
     * 启用或禁用分析器
     */
    public void setAnalyzerEnabled(Analyzer.AnalyzerType type, boolean enabled) {
        analyzers.put(type.name(), enabled);
    }
    
    /**
     * 获取分析器参数
     */
    public Map<String, Object> getAnalyzerParameters(Analyzer.AnalyzerType type) {
        return parameters.getOrDefault(type.name(), new HashMap<>());
    }
    
    /**
     * 设置分析器参数
     */
    public void setAnalyzerParameter(Analyzer.AnalyzerType type, String key, Object value) {
        parameters.computeIfAbsent(type.name(), k -> new HashMap<>()).put(key, value);
    }
    
    /**
     * 获取启用的分析器类型
     */
    public Set<String> getEnabledAnalyzers() {
        return analyzers.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toSet());
    }
    
    // Getters and Setters
    public Map<String, Boolean> getAnalyzers() {
        return analyzers;
    }
    
    public void setAnalyzers(Map<String, Boolean> analyzers) {
        this.analyzers = analyzers;
    }
    
    public Map<String, Map<String, Object>> getParameters() {
        return parameters;
    }
    
    public void setParameters(Map<String, Map<String, Object>> parameters) {
        this.parameters = parameters;
    }
    
    public OutputConfig getOutput() {
        return output;
    }
    
    public void setOutput(OutputConfig output) {
        this.output = output;
    }
    
    public PerformanceConfig getPerformance() {
        return performance;
    }
    
    public void setPerformance(PerformanceConfig performance) {
        this.performance = performance;
    }
    
    /**
     * 输出配置
     */
    public static class OutputConfig {
        private String format = "JSON";
        private String outputPath = "analysis-results";
        private boolean generateHtmlReport = true;
        private boolean generateJsonReport = true;
        
        // Getters and Setters
        public String getFormat() {
            return format;
        }
        
        public void setFormat(String format) {
            this.format = format;
        }
        
        public String getOutputPath() {
            return outputPath;
        }
        
        public void setOutputPath(String outputPath) {
            this.outputPath = outputPath;
        }
        
        public boolean isGenerateHtmlReport() {
            return generateHtmlReport;
        }
        
        public void setGenerateHtmlReport(boolean generateHtmlReport) {
            this.generateHtmlReport = generateHtmlReport;
        }
        
        public boolean isGenerateJsonReport() {
            return generateJsonReport;
        }
        
        public void setGenerateJsonReport(boolean generateJsonReport) {
            this.generateJsonReport = generateJsonReport;
        }
    }
    
    /**
     * 性能配置
     */
    public static class PerformanceConfig {
        private int maxThreads = Runtime.getRuntime().availableProcessors();
        private long maxMemoryMb = 1024;
        private int batchSize = 100;
        
        // Getters and Setters
        public int getMaxThreads() {
            return maxThreads;
        }
        
        public void setMaxThreads(int maxThreads) {
            this.maxThreads = maxThreads;
        }
        
        public long getMaxMemoryMb() {
            return maxMemoryMb;
        }
        
        public void setMaxMemoryMb(long maxMemoryMb) {
            this.maxMemoryMb = maxMemoryMb;
        }
        
        public int getBatchSize() {
            return batchSize;
        }
        
        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }
    }
}