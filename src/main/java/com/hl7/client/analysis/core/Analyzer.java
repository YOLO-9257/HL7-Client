package com.hl7.client.analysis.core;

import com.hl7.client.analysis.model.AnalysisResult;
import com.hl7.client.analysis.model.ProjectInfo;

/**
 * 分析器接口
 * 所有具体的分析器都需要实现此接口
 */
public interface Analyzer {
    
    /**
     * 获取分析器类型
     * @return 分析器类型
     */
    AnalyzerType getType();
    
    /**
     * 执行分析
     * @param projectInfo 项目信息
     * @param resultBuilder 结果构建器
     */
    void analyze(ProjectInfo projectInfo, AnalysisResult.Builder resultBuilder);
    
    /**
     * 分析器类型枚举
     */
    enum AnalyzerType {
        STATIC_CODE("静态代码分析"),
        DEPENDENCY("依赖关系分析"),
        CONFIGURATION("配置文件分析"),
        CODE_QUALITY("代码质量分析"),
        EXCEPTION_HANDLING("异常处理分析"),
        LOGGING("日志记录分析");
        
        private final String description;
        
        AnalyzerType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}