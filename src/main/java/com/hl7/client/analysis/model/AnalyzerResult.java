package com.hl7.client.analysis.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分析器结果
 * 包含单个分析器的分析结果和统计信息
 */
public class AnalyzerResult {
    
    private final String analyzerType;
    private final boolean success;
    private final String errorMessage;
    private final long executionTime;
    private final List<Issue> issues;
    private final Map<String, Object> metrics;
    
    private AnalyzerResult(Builder builder) {
        this.analyzerType = builder.analyzerType;
        this.success = builder.success;
        this.errorMessage = builder.errorMessage;
        this.executionTime = builder.executionTime;
        this.issues = new ArrayList<>(builder.issues);
        this.metrics = new HashMap<>(builder.metrics);
    }
    
    public String getAnalyzerType() {
        return analyzerType;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public long getExecutionTime() {
        return executionTime;
    }
    
    public List<Issue> getIssues() {
        return new ArrayList<>(issues);
    }
    
    public Map<String, Object> getMetrics() {
        return new HashMap<>(metrics);
    }
    
    public int getIssueCount() {
        return issues.size();
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * 分析器结果构建器
     */
    public static class Builder {
        private String analyzerType;
        private boolean success = true;
        private String errorMessage;
        private long executionTime;
        private List<Issue> issues = new ArrayList<>();
        private Map<String, Object> metrics = new HashMap<>();
        
        public Builder analyzerType(String analyzerType) {
            this.analyzerType = analyzerType;
            return this;
        }
        
        public Builder success(boolean success) {
            this.success = success;
            return this;
        }
        
        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            this.success = false;
            return this;
        }
        
        public Builder executionTime(long executionTime) {
            this.executionTime = executionTime;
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
        
        public AnalyzerResult build() {
            if (analyzerType == null) {
                throw new IllegalStateException("Analyzer type is required");
            }
            return new AnalyzerResult(this);
        }
    }
}