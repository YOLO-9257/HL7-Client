package com.hl7.client.analysis.model;

import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 分析结果测试
 */
class AnalysisResultTest {
    
    @Test
    void testAnalysisResultBuilder() {
        // 创建测试项目信息
        ProjectInfo projectInfo = ProjectInfo.builder()
                .projectPath(Paths.get("/test/project"))
                .projectName("test-project")
                .build();
        
        // 创建测试问题
        Issue issue1 = Issue.builder()
                .title("未使用的方法")
                .description("方法 testMethod 未被使用")
                .category(Issue.Category.UNUSED_CODE)
                .severity(Issue.Severity.MEDIUM)
                .build();
        
        Issue issue2 = Issue.builder()
                .title("未使用的导入")
                .description("导入 java.util.List 未被使用")
                .category(Issue.Category.UNUSED_CODE)
                .severity(Issue.Severity.LOW)
                .build();
        
        // 构建分析结果
        AnalysisResult result = AnalysisResult.builder()
                .projectInfo(projectInfo)
                .addIssue(issue1)
                .addIssue(issue2)
                .addMetric("totalFiles", 10)
                .addMetric("linesOfCode", 1000)
                .build();
        
        // 验证结果
        assertNotNull(result);
        assertEquals(projectInfo, result.getProjectInfo());
        assertEquals(2, result.getTotalIssues());
        assertEquals(1, result.getIssueCount(Issue.Severity.MEDIUM));
        assertEquals(1, result.getIssueCount(Issue.Severity.LOW));
        assertEquals(0, result.getIssueCount(Issue.Severity.HIGH));
        
        // 验证指标
        assertEquals(10, result.getMetrics().get("totalFiles"));
        assertEquals(1000, result.getMetrics().get("linesOfCode"));
        
        // 验证时间
        assertNotNull(result.getAnalysisTime());
    }
    
    @Test
    void testIssueBuilder() {
        Issue issue = Issue.builder()
                .title("测试问题")
                .description("这是一个测试问题")
                .category(Issue.Category.CODE_QUALITY)
                .severity(Issue.Severity.HIGH)
                .filePath(Paths.get("/test/file.java"))
                .lineNumber(42)
                .suggestion("建议修复此问题")
                .build();
        
        assertNotNull(issue);
        assertEquals("测试问题", issue.getTitle());
        assertEquals("这是一个测试问题", issue.getDescription());
        assertEquals(Issue.Category.CODE_QUALITY, issue.getCategory());
        assertEquals(Issue.Severity.HIGH, issue.getSeverity());
        assertEquals(42, issue.getLineNumber());
        assertEquals("建议修复此问题", issue.getSuggestion());
        assertNotNull(issue.getId());
    }
}