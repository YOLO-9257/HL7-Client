package com.hl7.client.analysis.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分析结果
 * 包含所有分析器的分析结果和统计信息
 */
public class AnalysisResult {
    
    private final ProjectInfo projectInfo;
    private final LocalDateTime analysisTime;
    private final List<Issue> issues;
    private final Map<String, Object> metrics;
    private final Map<String, AnalyzerResult> analyzerResults;
    
    private AnalysisResult(Builder builder) {
        this.projectInfo = builder.projectInfo;
        this.analysisTime = LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(builder.analysisTime), 
            ZoneId.systemDefault()
        );
        this.issues = new ArrayList<>(builder.issues);
        this.metrics = new HashMap<>(builder.metrics);
        this.analyzerResults = new HashMap<>(builder.analyzerResults);
    }
    
    public ProjectInfo getProjectInfo() {
        return projectInfo;
    }
    
    public LocalDateTime getAnalysisTime() {
        return analysisTime;
    }
    
    public List<Issue> getIssues() {
        return new ArrayList<>(issues);
    }
    
    public Map<String, Object> getMetrics() {
        return new HashMap<>(metrics);
    }
    
    public Map<String, AnalyzerResult> getAnalyzerResults() {
        return new HashMap<>(analyzerResults);
    }
    
    public int getTotalIssues() {
        return issues.size();
    }
    
    public long getIssueCount(Issue.Severity severity) {
        return issues.stream()
                .filter(issue -> issue.getSeverity() == severity)
                .count();
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * 分析结果构建器
     */
    public static class Builder {
        private ProjectInfo projectInfo;
        private long analysisTime;
        private List<Issue> issues = new ArrayList<>();
        private Map<String, Object> metrics = new HashMap<>();
        private Map<String, AnalyzerResult> analyzerResults = new HashMap<>();
        
        public Builder projectInfo(ProjectInfo projectInfo) {
            this.projectInfo = projectInfo;
            return this;
        }
        
        public Builder analysisTime(long analysisTime) {
            this.analysisTime = analysisTime;
            return this;
        }
        
        public Builder addIssue(Issue issue) {
            this.issues.add(issue);
            return this;
        }
        
        public Builder addIssues(List<Issue> issues) {
            this.issues.addAll(issues);
            return this;
        }
        
        public Builder addMetric(String key, Object value) {
            this.metrics.put(key, value);
            return this;
        }
        
        public Builder addAnalyzerResult(String analyzerType, AnalyzerResult result) {
            this.analyzerResults.put(analyzerType, result);
            return this;
        }
        
        public AnalysisResult build() {
            if (projectInfo == null) {
                throw new IllegalStateException("ProjectInfo is required");
            }
            if (analysisTime == 0) {
                analysisTime = System.currentTimeMillis();
            }
            return new AnalysisResult(this);
        }
    }
}