package com.hl7.client.analysis.report;

import com.hl7.client.analysis.model.AnalyzerResult;
import com.hl7.client.analysis.model.Issue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 报告数据
 * 用于序列化的报告数据结构
 */
public class ReportData {
    
    private String projectName;
    private String projectPath;
    private LocalDateTime analysisTime;
    private int totalIssues;
    private List<Issue> issues;
    private Map<String, Object> metrics;
    private Map<String, AnalyzerResult> analyzerResults;
    private Statistics statistics;
    
    // Getters and Setters
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public String getProjectPath() {
        return projectPath;
    }
    
    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }
    
    public LocalDateTime getAnalysisTime() {
        return analysisTime;
    }
    
    public void setAnalysisTime(LocalDateTime analysisTime) {
        this.analysisTime = analysisTime;
    }
    
    public int getTotalIssues() {
        return totalIssues;
    }
    
    public void setTotalIssues(int totalIssues) {
        this.totalIssues = totalIssues;
    }
    
    public List<Issue> getIssues() {
        return issues;
    }
    
    public void setIssues(List<Issue> issues) {
        this.issues = issues;
    }
    
    public Map<String, Object> getMetrics() {
        return metrics;
    }
    
    public void setMetrics(Map<String, Object> metrics) {
        this.metrics = metrics;
    }
    
    public Map<String, AnalyzerResult> getAnalyzerResults() {
        return analyzerResults;
    }
    
    public void setAnalyzerResults(Map<String, AnalyzerResult> analyzerResults) {
        this.analyzerResults = analyzerResults;
    }
    
    public Statistics getStatistics() {
        return statistics;
    }
    
    public void setStatistics(Statistics statistics) {
        this.statistics = statistics;
    }
    
    /**
     * 统计信息
     */
    public static class Statistics {
        private int totalJavaFiles;
        private long totalLinesOfCode;
        private long criticalIssues;
        private long highIssues;
        private long mediumIssues;
        private long lowIssues;
        
        // Getters and Setters
        public int getTotalJavaFiles() {
            return totalJavaFiles;
        }
        
        public void setTotalJavaFiles(int totalJavaFiles) {
            this.totalJavaFiles = totalJavaFiles;
        }
        
        public long getTotalLinesOfCode() {
            return totalLinesOfCode;
        }
        
        public void setTotalLinesOfCode(long totalLinesOfCode) {
            this.totalLinesOfCode = totalLinesOfCode;
        }
        
        public long getCriticalIssues() {
            return criticalIssues;
        }
        
        public void setCriticalIssues(long criticalIssues) {
            this.criticalIssues = criticalIssues;
        }
        
        public long getHighIssues() {
            return highIssues;
        }
        
        public void setHighIssues(long highIssues) {
            this.highIssues = highIssues;
        }
        
        public long getMediumIssues() {
            return mediumIssues;
        }
        
        public void setMediumIssues(long mediumIssues) {
            this.mediumIssues = mediumIssues;
        }
        
        public long getLowIssues() {
            return lowIssues;
        }
        
        public void setLowIssues(long lowIssues) {
            this.lowIssues = lowIssues;
        }
    }
}