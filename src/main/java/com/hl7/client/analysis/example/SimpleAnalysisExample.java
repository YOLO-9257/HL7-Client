package com.hl7.client.analysis.example;

import com.hl7.client.analysis.parser.JavaSourceParser;
import com.hl7.client.analysis.parser.CodeElementExtractor;
import com.hl7.client.analysis.parser.JavaParseResult;
import com.hl7.client.analysis.parser.JavaParseException;
import com.hl7.client.analysis.model.*;

import java.util.List;

/**
 * Java源代码分析器使用示例
 */
public class SimpleAnalysisExample {
    
    public static void main(String[] args) {
        // 示例：分析一个Java文件
        String filePath = "src/main/java/com/hl7/client/HspLisHl7ClientApplication.java";
        
        try {
            // 创建解析器
            JavaSourceParser parser = new JavaSourceParser();
            CodeElementExtractor extractor = new CodeElementExtractor();
            
            // 解析文件
            JavaParseResult result = parser.parseFile(filePath);
            
            // 输出基本信息
            System.out.println("=== 文件解析结果 ===");
            System.out.println("文件路径: " + result.getFilePath());
            System.out.println("包名: " + result.getPackageName());
            System.out.println("导入语句数量: " + (result.getImports() != null ? result.getImports().size() : 0));
            System.out.println("类数量: " + (result.getClasses() != null ? result.getClasses().size() : 0));
            
            // 输出统计信息
            JavaParseResult.ParseStatistics stats = result.getStatistics();
            System.out.println("\n=== 统计信息 ===");
            System.out.println("导入语句: " + stats.getImportCount());
            System.out.println("类: " + stats.getClassCount());
            System.out.println("方法: " + stats.getMethodCount());
            System.out.println("字段: " + stats.getFieldCount());
            
            // 使用提取器获取特定元素
            System.out.println("\n=== 代码元素提取 ===");
            
            // 提取所有方法
            List<ParsedMethod> methods = extractor.extractMethods(filePath);
            System.out.println("总方法数: " + methods.size());
            
            // 提取私有方法
            List<ParsedMethod> privateMethods = extractor.extractPrivateMethods(filePath);
            System.out.println("私有方法数: " + privateMethods.size());
            if (!privateMethods.isEmpty()) {
                System.out.println("私有方法列表:");
                for (ParsedMethod method : privateMethods) {
                    System.out.println("  - " + method.getName() + " (行号: " + method.getLineNumber() + ")");
                }
            }
            
            // 提取静态方法
            List<ParsedMethod> staticMethods = extractor.extractStaticMethods(filePath);
            System.out.println("静态方法数: " + staticMethods.size());
            if (!staticMethods.isEmpty()) {
                System.out.println("静态方法列表:");
                for (ParsedMethod method : staticMethods) {
                    System.out.println("  - " + method.getName() + " (行号: " + method.getLineNumber() + ")");
                }
            }
            
            // 提取所有字段
            List<ParsedField> fields = extractor.extractFields(filePath);
            System.out.println("总字段数: " + fields.size());
            
            // 提取私有字段
            List<ParsedField> privateFields = extractor.extractPrivateFields(filePath);
            System.out.println("私有字段数: " + privateFields.size());
            if (!privateFields.isEmpty()) {
                System.out.println("私有字段列表:");
                for (ParsedField field : privateFields) {
                    System.out.println("  - " + field.getName() + " : " + field.getType() + " (行号: " + field.getLineNumber() + ")");
                }
            }
            
            // 提取导入语句
            List<ParsedImport> imports = extractor.extractImports(filePath);
            System.out.println("导入语句数: " + imports.size());
            
            // 提取静态导入
            List<ParsedImport> staticImports = extractor.extractStaticImports(filePath);
            System.out.println("静态导入数: " + staticImports.size());
            
            // 提取通配符导入
            List<ParsedImport> wildcardImports = extractor.extractWildcardImports(filePath);
            System.out.println("通配符导入数: " + wildcardImports.size());
            
        } catch (JavaParseException e) {
            System.err.println("解析文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}