package com.hl7.client.analysis.model;

import java.util.List;
import java.util.Map;

/**
 * 使用情况分析结果
 */
public class UsageAnalysisResult {
    
    private String projectPath;
    private List<UnusedElement> unusedMethods;
    private List<UnusedElement> unusedFields;
    private List<UnusedElement> unusedImports;
    private List<UnusedElement> deadCode;
    private Map<String, Integer> usageCount;
    private long analysisTimeMs;
    private int totalFilesAnalyzed;
    
    public UsageAnalysisResult() {}
    
    public UsageAnalysisResult(String projectPath) {
        this.projectPath = projectPath;
    }
    
    // Getters and setters
    public String getProjectPath() { return projectPath; }
    public void setProjectPath(String projectPath) { this.projectPath = projectPath; }
    
    public List<UnusedElement> getUnusedMethods() { return unusedMethods; }
    public void setUnusedMethods(List<UnusedElement> unusedMethods) { this.unusedMethods = unusedMethods; }
    
    public List<UnusedElement> getUnusedFields() { return unusedFields; }
    public void setUnusedFields(List<UnusedElement> unusedFields) { this.unusedFields = unusedFields; }
    
    public List<UnusedElement> getUnusedImports() { return unusedImports; }
    public void setUnusedImports(List<UnusedElement> unusedImports) { this.unusedImports = unusedImports; }
    
    public List<UnusedElement> getDeadCode() { return deadCode; }
    public void setDeadCode(List<UnusedElement> deadCode) { this.deadCode = deadCode; }
    
    public Map<String, Integer> getUsageCount() { return usageCount; }
    public void setUsageCount(Map<String, Integer> usageCount) { this.usageCount = usageCount; }
    
    public long getAnalysisTimeMs() { return analysisTimeMs; }
    public void setAnalysisTimeMs(long analysisTimeMs) { this.analysisTimeMs = analysisTimeMs; }
    
    public int getTotalFilesAnalyzed() { return totalFilesAnalyzed; }
    public void setTotalFilesAnalyzed(int totalFilesAnalyzed) { this.totalFilesAnalyzed = totalFilesAnalyzed; }
    
    /**
     * 获取总的未使用元素数量
     */
    public int getTotalUnusedElements() {
        int total = 0;
        if (unusedMethods != null) total += unusedMethods.size();
        if (unusedFields != null) total += unusedFields.size();
        if (unusedImports != null) total += unusedImports.size();
        if (deadCode != null) total += deadCode.size();
        return total;
    }
    
    /**
     * 检查是否有未使用的元素
     */
    public boolean hasUnusedElements() {
        return getTotalUnusedElements() > 0;
    }
    
    @Override
    public String toString() {
        return "UsageAnalysisResult{" +
                "projectPath='" + projectPath + '\'' +
                ", unusedMethods=" + (unusedMethods != null ? unusedMethods.size() : 0) +
                ", unusedFields=" + (unusedFields != null ? unusedFields.size() : 0) +
                ", unusedImports=" + (unusedImports != null ? unusedImports.size() : 0) +
                ", deadCode=" + (deadCode != null ? deadCode.size() : 0) +
                ", totalFilesAnalyzed=" + totalFilesAnalyzed +
                ", analysisTimeMs=" + analysisTimeMs +
                '}';
    }
}