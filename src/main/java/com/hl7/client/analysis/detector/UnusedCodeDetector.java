package com.hl7.client.analysis.detector;

import com.hl7.client.analysis.model.UnusedElement;
import com.hl7.client.analysis.model.UsageAnalysisResult;
import com.hl7.client.analysis.parser.JavaParseException;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * 未使用代码检测器
 * 集成私有方法使用情况分析器、导入语句使用检查器和死代码检测器
 * 提供统一的API用于检测未使用的代码元素
 */
public class UnusedCodeDetector {
    
    private final PrivateMethodUsageAnalyzer methodAnalyzer;
    private final ImportUsageChecker importChecker;
    private final DeadCodeDetector deadCodeDetector;
    
    public UnusedCodeDetector() {
        this.methodAnalyzer = new PrivateMethodUsageAnalyzer();
        this.importChecker = new ImportUsageChecker();
        this.deadCodeDetector = new DeadCodeDetector();
    }
    
    /**
     * 分析单个文件中的未使用代码
     * @param filePath 文件路径
     * @return 分析结果
     */
    public UsageAnalysisResult analyzeFile(String filePath) {
        UsageAnalysisResult result = new UsageAnalysisResult(filePath);
        result.setTotalFilesAnalyzed(1);
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 分析未使用的私有方法
            List<UnusedElement> unusedMethods = methodAnalyzer.analyzeFile(filePath);
            result.setUnusedMethods(unusedMethods);
            
            // 分析未使用的导入语句
            List<UnusedElement> unusedImports = importChecker.checkFile(filePath);
            result.setUnusedImports(unusedImports);
            
            // 分析死代码
            List<UnusedElement> deadCode = deadCodeDetector.detectDeadCode(filePath);
            result.setDeadCode(deadCode);
            
        } catch (JavaParseException e) {
            System.err.println("Error analyzing file " + filePath + ": " + e.getMessage());
        }
        
        long endTime = System.currentTimeMillis();
        result.setAnalysisTimeMs(endTime - startTime);
        
        return result;
    }
    
    /**
     * 分析多个文件中的未使用代码
     * @param filePaths 文件路径列表
     * @return 分析结果
     */
    public UsageAnalysisResult analyzeFiles(List<String> filePaths) {
        UsageAnalysisResult result = new UsageAnalysisResult();
        result.setTotalFilesAnalyzed(filePaths.size());
        
        long startTime = System.currentTimeMillis();
        
        List<UnusedElement> allUnusedMethods = new ArrayList<>();
        List<UnusedElement> allUnusedImports = new ArrayList<>();
        List<UnusedElement> allDeadCode = new ArrayList<>();
        
        // 对于小数量的文件，直接顺序处理
        if (filePaths.size() <= 2) {
            for (String filePath : filePaths) {
                try {
                    // 检查文件是否存在
                    File file = new File(filePath);
                    if (!file.exists() || !file.isFile()) {
                        System.err.println("File not found: " + filePath);
                        continue;
                    }
                    
                    // 分析未使用的私有方法
                    try {
                        List<UnusedElement> unusedMethods = methodAnalyzer.analyzeFile(filePath);
                        if (unusedMethods != null) {
                            allUnusedMethods.addAll(unusedMethods);
                        }
                    } catch (Exception e) {
                        System.err.println("Error analyzing methods in file " + filePath + ": " + e.getMessage());
                    }
                    
                    // 分析未使用的导入语句
                    try {
                        List<UnusedElement> unusedImports = importChecker.checkFile(filePath);
                        if (unusedImports != null) {
                            allUnusedImports.addAll(unusedImports);
                        }
                    } catch (Exception e) {
                        System.err.println("Error analyzing imports in file " + filePath + ": " + e.getMessage());
                    }
                    
                    // 分析死代码
                    try {
                        List<UnusedElement> deadCode = deadCodeDetector.detectDeadCode(filePath);
                        if (deadCode != null) {
                            allDeadCode.addAll(deadCode);
                        }
                    } catch (Exception e) {
                        System.err.println("Error detecting dead code in file " + filePath + ": " + e.getMessage());
                    }
                } catch (Exception e) {
                    System.err.println("Error analyzing file " + filePath + ": " + e.getMessage());
                }
            }
        } else {
            // 使用线程池并行处理多个文件
            int numThreads = Math.min(Runtime.getRuntime().availableProcessors(), filePaths.size());
            ExecutorService executor = Executors.newFixedThreadPool(numThreads);
            
            try {
                List<Future<FileAnalysisResult>> futures = new ArrayList<>();
                
                // 提交任务
                for (String filePath : filePaths) {
                    futures.add(executor.submit(() -> analyzeFileInternal(filePath)));
                }
                
                // 收集结果
                for (Future<FileAnalysisResult> future : futures) {
                    try {
                        FileAnalysisResult fileResult = future.get();
                        if (fileResult.unusedMethods != null) {
                            allUnusedMethods.addAll(fileResult.unusedMethods);
                        }
                        if (fileResult.unusedImports != null) {
                            allUnusedImports.addAll(fileResult.unusedImports);
                        }
                        if (fileResult.deadCode != null) {
                            allDeadCode.addAll(fileResult.deadCode);
                        }
                    } catch (Exception e) {
                        System.err.println("Error getting analysis result: " + e.getMessage());
                    }
                }
            } finally {
                executor.shutdown();
            }
        }
        
        result.setUnusedMethods(allUnusedMethods);
        result.setUnusedImports(allUnusedImports);
        result.setDeadCode(allDeadCode);
        
        long endTime = System.currentTimeMillis();
        result.setAnalysisTimeMs(endTime - startTime);
        
        return result;
    }
    
    /**
     * 分析项目目录中的未使用代码
     * @param projectPath 项目路径
     * @param fileExtensions 要分析的文件扩展名（如 "java"）
     * @return 分析结果
     */
    public UsageAnalysisResult analyzeProject(String projectPath, String... fileExtensions) {
        List<String> filePaths = findJavaFiles(projectPath, fileExtensions);
        UsageAnalysisResult result = analyzeFiles(filePaths);
        result.setProjectPath(projectPath);
        return result;
    }
    
    /**
     * 查找指定目录下的Java文件
     */
    private List<String> findJavaFiles(String directoryPath, String... extensions) {
        List<String> filePaths = new ArrayList<>();
        Set<String> extensionSet = new HashSet<>(Arrays.asList(extensions));
        
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return filePaths;
        }
        
        findFilesRecursively(directory, extensionSet, filePaths);
        return filePaths;
    }
    
    /**
     * 递归查找文件
     */
    private void findFilesRecursively(File directory, Set<String> extensions, List<String> filePaths) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        
        for (File file : files) {
            if (file.isDirectory()) {
                // 跳过常见的非源代码目录
                String dirName = file.getName().toLowerCase();
                if (dirName.equals("target") || dirName.equals("build") || 
                    dirName.equals("node_modules") || dirName.equals(".git")) {
                    continue;
                }
                findFilesRecursively(file, extensions, filePaths);
            } else {
                String fileName = file.getName();
                int lastDotIndex = fileName.lastIndexOf('.');
                if (lastDotIndex > 0) {
                    String extension = fileName.substring(lastDotIndex + 1);
                    if (extensions.contains(extension)) {
                        filePaths.add(file.getAbsolutePath());
                    }
                }
            }
        }
    }
    
    /**
     * 内部方法，用于并行分析单个文件
     */
    private FileAnalysisResult analyzeFileInternal(String filePath) {
        FileAnalysisResult result = new FileAnalysisResult();
        
        try {
            // 检查文件是否存在
            File file = new File(filePath);
            if (!file.exists() || !file.isFile()) {
                System.err.println("File not found: " + filePath);
                return result;
            }
            
            try {
                result.unusedMethods = methodAnalyzer.analyzeFile(filePath);
            } catch (JavaParseException e) {
                System.err.println("Error analyzing methods in file " + filePath + ": " + e.getMessage());
            }
            
            try {
                result.unusedImports = importChecker.checkFile(filePath);
            } catch (JavaParseException e) {
                System.err.println("Error analyzing imports in file " + filePath + ": " + e.getMessage());
            }
            
            try {
                result.deadCode = deadCodeDetector.detectDeadCode(filePath);
            } catch (JavaParseException e) {
                System.err.println("Error detecting dead code in file " + filePath + ": " + e.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Error analyzing file " + filePath + ": " + e.getMessage());
        }
        
        // 确保返回的列表不为null
        if (result.unusedMethods == null) {
            result.unusedMethods = new ArrayList<>();
        }
        if (result.unusedImports == null) {
            result.unusedImports = new ArrayList<>();
        }
        if (result.deadCode == null) {
            result.deadCode = new ArrayList<>();
        }
        
        return result;
    }
    
    /**
     * 内部类，用于存储单个文件的分析结果
     */
    private static class FileAnalysisResult {
        List<UnusedElement> unusedMethods;
        List<UnusedElement> unusedImports;
        List<UnusedElement> deadCode;
    }
    
    /**
     * 生成未使用代码的统计信息
     * @param result 分析结果
     * @return 统计信息字符串
     */
    public String generateStatistics(UsageAnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("未使用代码分析统计信息:\n");
        sb.append("------------------------\n");
        sb.append("分析文件数: ").append(result.getTotalFilesAnalyzed()).append("\n");
        sb.append("分析耗时: ").append(result.getAnalysisTimeMs()).append(" ms\n");
        sb.append("未使用私有方法: ").append(result.getUnusedMethods() != null ? result.getUnusedMethods().size() : 0).append("\n");
        sb.append("未使用导入语句: ").append(result.getUnusedImports() != null ? result.getUnusedImports().size() : 0).append("\n");
        sb.append("死代码块数量: ").append(result.getDeadCode() != null ? result.getDeadCode().size() : 0).append("\n");
        sb.append("总未使用元素: ").append(result.getTotalUnusedElements()).append("\n");
        
        return sb.toString();
    }
    
    /**
     * 生成详细的未使用代码报告
     * @param result 分析结果
     * @return 报告字符串
     */
    public String generateDetailedReport(UsageAnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("未使用代码详细报告:\n");
        sb.append("========================\n\n");
        
        // 添加统计信息
        sb.append(generateStatistics(result)).append("\n\n");
        
        // 未使用的私有方法
        if (result.getUnusedMethods() != null && !result.getUnusedMethods().isEmpty()) {
            sb.append("未使用的私有方法:\n");
            sb.append("------------------------\n");
            for (UnusedElement method : result.getUnusedMethods()) {
                sb.append(formatElementInfo(method)).append("\n");
            }
            sb.append("\n");
        }
        
        // 未使用的导入语句
        if (result.getUnusedImports() != null && !result.getUnusedImports().isEmpty()) {
            sb.append("未使用的导入语句:\n");
            sb.append("------------------------\n");
            for (UnusedElement importStmt : result.getUnusedImports()) {
                sb.append(formatElementInfo(importStmt)).append("\n");
            }
            sb.append("\n");
        }
        
        // 死代码
        if (result.getDeadCode() != null && !result.getDeadCode().isEmpty()) {
            sb.append("死代码和不可达代码:\n");
            sb.append("------------------------\n");
            for (UnusedElement deadCode : result.getDeadCode()) {
                sb.append(formatElementInfo(deadCode)).append("\n");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
    
    /**
     * 格式化未使用元素信息
     */
    private String formatElementInfo(UnusedElement element) {
        StringBuilder sb = new StringBuilder();
        sb.append("文件: ").append(getRelativePath(element.getFilePath())).append("\n");
        sb.append("行号: ").append(element.getLineNumber()).append("\n");
        
        if (element.getClassName() != null) {
            sb.append("类名: ").append(element.getClassName()).append("\n");
        }
        
        sb.append("元素: ").append(element.getElementName()).append("\n");
        sb.append("类型: ").append(element.getType()).append("\n");
        sb.append("原因: ").append(element.getReason()).append("\n");
        sb.append("---\n");
        
        return sb.toString();
    }
    
    /**
     * 获取相对路径
     */
    private String getRelativePath(String absolutePath) {
        try {
            Path currentPath = Paths.get("").toAbsolutePath();
            Path filePath = Paths.get(absolutePath);
            
            if (absolutePath.startsWith(currentPath.toString())) {
                return currentPath.relativize(filePath).toString();
            }
        } catch (Exception e) {
            // 忽略异常，返回原始路径
        }
        
        return absolutePath;
    }
}