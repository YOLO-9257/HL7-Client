# 代码分析框架

## 概述

这是一个用于Java项目代码分析和优化的核心框架。该框架提供了项目扫描、分析执行、结果管理和报告生成的完整基础设施。

## 核心组件

### 1. 核心分析引擎 (core)

- **AnalysisEngine**: 主要的分析协调器，管理分析流程
- **ProjectScanner**: 项目扫描器，识别和分析项目结构
- **Analyzer**: 分析器接口，定义分析器的通用行为
- **AnalysisException**: 分析过程中的异常处理

### 2. 数据模型 (model)

- **AnalysisResult**: 分析结果的完整数据结构
- **ProjectInfo**: 项目信息，包含文件结构和元数据
- **SourceFile**: 源文件信息和统计数据
- **Issue**: 分析发现的问题或建议
- **AnalyzerResult**: 单个分析器的执行结果

### 3. 配置管理 (config)

- **AnalysisConfiguration**: 分析配置管理，支持分析器启用/禁用和参数配置
- 支持通过 `analysis.properties` 文件进行配置

### 4. 报告生成 (report)

- **ReportGenerator**: 报告生成器接口
- **JsonReportGenerator**: JSON格式报告生成器
- **ReportService**: 报告服务，管理多种报告格式
- **ReportData**: 报告数据结构

### 5. 日志记录 (logging)

- **AnalysisLogger**: 结构化日志记录器，支持MDC上下文

## 使用方式

### 基本使用

```java
// 创建配置
AnalysisConfiguration configuration = new AnalysisConfiguration();

// 创建项目扫描器
ProjectScanner projectScanner = new ProjectScanner();

// 创建分析器列表
List<Analyzer> analyzers = Arrays.asList(new YourAnalyzer());

// 创建分析引擎
AnalysisEngine analysisEngine = new AnalysisEngine(
    projectScanner, configuration, analyzers);

// 执行分析
Path projectPath = Paths.get("your-project-path");
AnalysisResult result = analysisEngine.analyzeProject(projectPath);

// 生成报告
ReportService reportService = new ReportService(reportGenerators, configuration);
List<Path> reports = reportService.generateReports(result);
```

### 自定义分析器

```java
public class CustomAnalyzer implements Analyzer {
    
    @Override
    public AnalyzerType getType() {
        return AnalyzerType.STATIC_CODE;
    }
    
    @Override
    public void analyze(ProjectInfo projectInfo, AnalysisResult.Builder resultBuilder) {
        // 实现你的分析逻辑
        for (SourceFile sourceFile : projectInfo.getJavaFiles()) {
            // 分析源文件
            // 创建问题
            Issue issue = Issue.builder()
                    .title("发现的问题")
                    .description("问题描述")
                    .category(Issue.Category.CODE_QUALITY)
                    .severity(Issue.Severity.MEDIUM)
                    .filePath(sourceFile.getFilePath())
                    .build();
            
            resultBuilder.addIssue(issue);
        }
    }
}
```

## 配置文件

在 `src/main/resources/analysis.properties` 中配置分析参数：

```properties
# 启用/禁用分析器
analysis.analyzers.STATIC_CODE=true
analysis.analyzers.DEPENDENCY=true

# 输出配置
analysis.output.format=JSON
analysis.output.outputPath=analysis-results

# 性能配置
analysis.performance.maxThreads=4
analysis.performance.maxMemoryMb=1024
```

## 扩展点

1. **自定义分析器**: 实现 `Analyzer` 接口
2. **自定义报告格式**: 实现 `ReportGenerator` 接口
3. **自定义配置**: 扩展 `AnalysisConfiguration` 类

## 测试

框架包含完整的单元测试：

```bash
mvn test -Dtest=ProjectScannerTest
mvn test -Dtest=AnalysisResultTest
```

## 示例

查看 `SimpleAnalysisExample` 类了解完整的使用示例。

## 架构设计

该框架采用插件化架构设计：

- **核心引擎**: 提供分析流程管理
- **分析器插件**: 可插拔的分析组件
- **报告生成器**: 支持多种输出格式
- **配置管理**: 灵活的配置系统
- **日志记录**: 结构化日志支持

这种设计使得框架具有良好的可扩展性和可维护性。