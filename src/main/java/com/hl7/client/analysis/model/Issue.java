package com.hl7.client.analysis.model;

import java.nio.file.Path;

/**
 * 分析问题
 * 表示分析过程中发现的问题或建议
 */
public class Issue {
    
    private final String id;
    private final String title;
    private final String description;
    private final Severity severity;
    private final Category category;
    private final Path filePath;
    private final Integer lineNumber;
    private final String suggestion;
    
    private Issue(Builder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.description = builder.description;
        this.severity = builder.severity;
        this.category = builder.category;
        this.filePath = builder.filePath;
        this.lineNumber = builder.lineNumber;
        this.suggestion = builder.suggestion;
    }
    
    public String getId() {
        return id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public Severity getSeverity() {
        return severity;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public Path getFilePath() {
        return filePath;
    }
    
    public Integer getLineNumber() {
        return lineNumber;
    }
    
    public String getSuggestion() {
        return suggestion;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * 问题严重程度
     */
    public enum Severity {
        LOW("低"),
        MEDIUM("中"),
        HIGH("高"),
        CRITICAL("严重");
        
        private final String description;
        
        Severity(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 问题分类
     */
    public enum Category {
        UNUSED_CODE("未使用代码"),
        UNUSED_DEPENDENCY("未使用依赖"),
        UNUSED_CONFIG("未使用配置"),
        CODE_QUALITY("代码质量"),
        EXCEPTION_HANDLING("异常处理"),
        LOGGING("日志记录"),
        PERFORMANCE("性能问题"),
        SECURITY("安全问题");
        
        private final String description;
        
        Category(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 问题构建器
     */
    public static class Builder {
        private String id;
        private String title;
        private String description;
        private Severity severity = Severity.MEDIUM;
        private Category category;
        private Path filePath;
        private Integer lineNumber;
        private String suggestion;
        
        public Builder id(String id) {
            this.id = id;
            return this;
        }
        
        public Builder title(String title) {
            this.title = title;
            return this;
        }
        
        public Builder description(String description) {
            this.description = description;
            return this;
        }
        
        public Builder severity(Severity severity) {
            this.severity = severity;
            return this;
        }
        
        public Builder category(Category category) {
            this.category = category;
            return this;
        }
        
        public Builder filePath(Path filePath) {
            this.filePath = filePath;
            return this;
        }
        
        public Builder lineNumber(Integer lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }
        
        public Builder suggestion(String suggestion) {
            this.suggestion = suggestion;
            return this;
        }
        
        public Issue build() {
            if (title == null || title.trim().isEmpty()) {
                throw new IllegalStateException("Title is required");
            }
            if (category == null) {
                throw new IllegalStateException("Category is required");
            }
            if (id == null) {
                id = generateId();
            }
            return new Issue(this);
        }
        
        private String generateId() {
            return "ISSUE_" + System.currentTimeMillis() + "_" + Math.abs(title.hashCode());
        }
    }
}