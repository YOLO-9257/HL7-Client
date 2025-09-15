package com.hl7.client.analysis.detector;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.hl7.client.analysis.model.ParsedMethod;
import com.hl7.client.analysis.model.UnusedElement;
import com.hl7.client.analysis.parser.CodeElementExtractor;
import com.hl7.client.analysis.parser.JavaParseException;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 私有方法使用情况分析器
 * 分析项目中私有方法的使用情况，识别未使用的私有方法
 */
public class PrivateMethodUsageAnalyzer {
    
    private final CodeElementExtractor extractor;
    private final JavaParser javaParser;
    
    public PrivateMethodUsageAnalyzer() {
        this.extractor = new CodeElementExtractor();
        this.javaParser = new JavaParser();
    }
    
    /**
     * 分析单个文件中的私有方法使用情况
     * @param filePath 文件路径
     * @return 未使用的私有方法列表
     * @throws JavaParseException 解析异常
     */
    public List<UnusedElement> analyzeFile(String filePath) throws JavaParseException {
        List<ParsedMethod> privateMethods = extractor.extractPrivateMethods(filePath);
        if (privateMethods.isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<String> usedMethods = findUsedMethods(filePath);
        List<UnusedElement> unusedMethods = new ArrayList<>();
        
        for (ParsedMethod method : privateMethods) {
            // 跳过构造函数和特殊方法
            if (isSpecialMethod(method)) {
                continue;
            }
            
            String methodSignature = createMethodSignature(method);
            if (!usedMethods.contains(methodSignature) && !usedMethods.contains(method.getName())) {
                UnusedElement unused = new UnusedElement(
                    filePath,
                    method.getName(),
                    UnusedElement.ElementType.METHOD,
                    method.getLineNumber(),
                    "私有方法未被调用"
                );
                unused.setClassName(method.getClassName());
                unused.setSignature(method.getSignature());
                unused.setPrivate(true);
                unused.setStatic(method.isStatic());
                unusedMethods.add(unused);
            }
        }
        
        return unusedMethods;
    }
    
    /**
     * 分析多个文件中的私有方法使用情况
     * @param filePaths 文件路径列表
     * @return 未使用的私有方法列表
     */
    public List<UnusedElement> analyzeFiles(List<String> filePaths) {
        List<UnusedElement> allUnusedMethods = new ArrayList<>();
        
        for (String filePath : filePaths) {
            try {
                List<UnusedElement> unusedMethods = analyzeFile(filePath);
                allUnusedMethods.addAll(unusedMethods);
            } catch (JavaParseException e) {
                // 记录错误但继续处理其他文件
                System.err.println("Error analyzing file " + filePath + ": " + e.getMessage());
            }
        }
        
        return allUnusedMethods;
    }
    
    /**
     * 查找文件中被使用的方法
     */
    private Set<String> findUsedMethods(String filePath) throws JavaParseException {
        Set<String> usedMethods = new HashSet<>();
        
        try {
            File file = new File(filePath);
            ParseResult<CompilationUnit> parseResult = javaParser.parse(file);
            
            if (!parseResult.isSuccessful()) {
                throw new JavaParseException("Failed to parse file: " + filePath);
            }
            
            CompilationUnit cu = parseResult.getResult().orElse(null);
            if (cu == null) {
                return usedMethods;
            }
            
            // 使用访问者模式查找方法调用
            MethodCallVisitor visitor = new MethodCallVisitor();
            visitor.visit(cu, usedMethods);
            
        } catch (FileNotFoundException e) {
            throw new JavaParseException("File not found: " + filePath, e);
        }
        
        return usedMethods;
    }
    
    /**
     * 创建方法签名用于匹配
     */
    private String createMethodSignature(ParsedMethod method) {
        StringBuilder sb = new StringBuilder();
        sb.append(method.getName()).append("(");
        if (method.getParameters() != null && !method.getParameters().isEmpty()) {
            List<String> paramTypes = method.getParameters().stream()
                .map(param -> {
                    // 提取参数类型（去掉参数名）
                    String[] parts = param.trim().split("\\s+");
                    return parts.length > 0 ? parts[0] : param;
                })
                .collect(Collectors.toList());
            sb.append(String.join(",", paramTypes));
        }
        sb.append(")");
        return sb.toString();
    }
    
    /**
     * 检查是否为特殊方法（构造函数、main方法等）
     */
    private boolean isSpecialMethod(ParsedMethod method) {
        String methodName = method.getName();
        
        // 构造函数
        if (methodName.equals(method.getClassName())) {
            return true;
        }
        
        // main方法
        if ("main".equals(methodName) && method.isStatic()) {
            return true;
        }
        
        // toString, equals, hashCode等常见覆盖方法
        if ("toString".equals(methodName) || "equals".equals(methodName) || 
            "hashCode".equals(methodName) || "clone".equals(methodName)) {
            return true;
        }
        
        // 带有特定注解的方法（如测试方法、Spring注解等）
        if (method.getAnnotations() != null) {
            for (String annotation : method.getAnnotations()) {
                if (annotation.contains("Test") || annotation.contains("Before") || 
                    annotation.contains("After") || annotation.contains("PostConstruct") ||
                    annotation.contains("PreDestroy") || annotation.contains("EventListener")) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * 方法调用访问者
     */
    private static class MethodCallVisitor extends VoidVisitorAdapter<Set<String>> {
        
        @Override
        public void visit(MethodCallExpr methodCall, Set<String> usedMethods) {
            super.visit(methodCall, usedMethods);
            
            String methodName = methodCall.getNameAsString();
            usedMethods.add(methodName);
            
            // 创建带参数的签名
            StringBuilder signature = new StringBuilder();
            signature.append(methodName).append("(");
            if (methodCall.getArguments() != null && !methodCall.getArguments().isEmpty()) {
                // 这里简化处理，实际应该根据参数类型推断
                for (int i = 0; i < methodCall.getArguments().size(); i++) {
                    signature.append("*");
                }
            }
            signature.append(")");
            usedMethods.add(signature.toString());
        }
    }
}