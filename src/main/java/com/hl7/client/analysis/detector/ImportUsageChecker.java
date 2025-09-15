package com.hl7.client.analysis.detector;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.hl7.client.analysis.model.ParsedImport;
import com.hl7.client.analysis.model.UnusedElement;
import com.hl7.client.analysis.parser.CodeElementExtractor;
import com.hl7.client.analysis.parser.JavaParseException;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 导入语句使用检查器
 * 检查Java文件中未使用的导入语句
 */
public class ImportUsageChecker {
    
    private final CodeElementExtractor extractor;
    private final JavaParser javaParser;
    
    // 常见的Java内置类型，不需要导入
    private static final Set<String> BUILT_IN_TYPES = new HashSet<String>() {{
        add("String"); add("Integer"); add("Long"); add("Double"); add("Float"); 
        add("Boolean"); add("Character"); add("Byte"); add("Short"); add("Object"); 
        add("Class"); add("System"); add("Math"); add("Thread");
    }};
    
    public ImportUsageChecker() {
        this.extractor = new CodeElementExtractor();
        this.javaParser = new JavaParser();
    }
    
    /**
     * 检查单个文件中的未使用导入
     * @param filePath 文件路径
     * @return 未使用的导入语句列表
     * @throws JavaParseException 解析异常
     */
    public List<UnusedElement> checkFile(String filePath) throws JavaParseException {
        List<ParsedImport> imports = extractor.extractImports(filePath);
        if (imports.isEmpty()) {
            return new ArrayList<>();
        }
        
        Set<String> usedTypes = findUsedTypes(filePath);
        List<UnusedElement> unusedImports = new ArrayList<>();
        
        for (ParsedImport importStmt : imports) {
            if (isImportUnused(importStmt, usedTypes)) {
                UnusedElement unused = new UnusedElement(
                    filePath,
                    importStmt.getImportStatement(),
                    UnusedElement.ElementType.IMPORT,
                    importStmt.getLineNumber(),
                    "导入语句未被使用"
                );
                unused.setClassName(importStmt.getClassName());
                unused.setStatic(importStmt.isStatic());
                unusedImports.add(unused);
            }
        }
        
        return unusedImports;
    }
    
    /**
     * 检查多个文件中的未使用导入
     * @param filePaths 文件路径列表
     * @return 未使用的导入语句列表
     */
    public List<UnusedElement> checkFiles(List<String> filePaths) {
        List<UnusedElement> allUnusedImports = new ArrayList<>();
        
        for (String filePath : filePaths) {
            try {
                List<UnusedElement> unusedImports = checkFile(filePath);
                allUnusedImports.addAll(unusedImports);
            } catch (JavaParseException e) {
                System.err.println("Error checking imports in file " + filePath + ": " + e.getMessage());
            }
        }
        
        return allUnusedImports;
    }
    
    /**
     * 查找文件中使用的类型
     */
    private Set<String> findUsedTypes(String filePath) throws JavaParseException {
        Set<String> usedTypes = new HashSet<>();
        
        try {
            File file = new File(filePath);
            ParseResult<CompilationUnit> parseResult = javaParser.parse(file);
            
            if (!parseResult.isSuccessful()) {
                throw new JavaParseException("Failed to parse file: " + filePath);
            }
            
            CompilationUnit cu = parseResult.getResult().orElse(null);
            if (cu == null) {
                return usedTypes;
            }
            
            // 使用访问者模式查找使用的类型
            TypeUsageVisitor visitor = new TypeUsageVisitor();
            visitor.visit(cu, usedTypes);
            
        } catch (FileNotFoundException e) {
            throw new JavaParseException("File not found: " + filePath, e);
        }
        
        return usedTypes;
    }
    
    /**
     * 检查导入是否未使用
     */
    private boolean isImportUnused(ParsedImport importStmt, Set<String> usedTypes) {
        String className = importStmt.getClassName();
        String packageName = importStmt.getPackageName();
        
        // 跳过通配符导入的检查（太复杂）
        if (importStmt.isWildcard()) {
            return false;
        }
        
        // 跳过java.lang包的导入（通常是自动导入的）
        if ("java.lang".equals(packageName)) {
            return true;
        }
        
        // 检查类名是否被使用
        if (usedTypes.contains(className)) {
            return false;
        }
        
        // 检查完全限定名是否被使用
        String fullyQualifiedName = importStmt.getFullyQualifiedName();
        if (usedTypes.contains(fullyQualifiedName)) {
            return false;
        }
        
        // 对于静态导入，检查是否有静态方法或字段被使用
        if (importStmt.isStatic()) {
            return !isStaticImportUsed(importStmt, usedTypes);
        }
        
        // 检查是否为注解使用（注解可能在注释中使用）
        if (isAnnotationImport(importStmt)) {
            return !isAnnotationUsed(className, usedTypes);
        }
        
        return true;
    }
    
    /**
     * 检查静态导入是否被使用
     */
    private boolean isStaticImportUsed(ParsedImport importStmt, Set<String> usedTypes) {
        String className = importStmt.getClassName();
        
        // 对于静态导入，className实际上是方法名或字段名
        // 检查静态方法或字段名是否被使用
        return usedTypes.contains(className) || 
               usedTypes.stream().anyMatch(type -> type.endsWith("." + className)) ||
               // 检查是否在代码中直接使用了这个标识符
               usedTypes.stream().anyMatch(type -> type.equals(className));
    }
    
    /**
     * 检查是否为注解导入
     */
    private boolean isAnnotationImport(ParsedImport importStmt) {
        String className = importStmt.getClassName();
        return className != null && (
            className.endsWith("Annotation") ||
            className.startsWith("@") ||
            importStmt.getPackageName() != null && 
            importStmt.getPackageName().contains("annotation")
        );
    }
    
    /**
     * 检查注解是否被使用
     */
    private boolean isAnnotationUsed(String className, Set<String> usedTypes) {
        // 检查注解名（带@和不带@）
        return usedTypes.contains("@" + className) || 
               usedTypes.contains(className) ||
               usedTypes.stream().anyMatch(type -> type.contains("@" + className));
    }
    
    /**
     * 类型使用访问者
     */
    private static class TypeUsageVisitor extends VoidVisitorAdapter<Set<String>> {
        
        @Override
        public void visit(CompilationUnit cu, Set<String> usedTypes) {
            super.visit(cu, usedTypes);
            
            // 获取代码内容，但排除import语句
            String nodeStr = cu.toString();
            
            // 移除import语句部分，只分析实际代码
            String[] lines = nodeStr.split("\n");
            StringBuilder codeWithoutImports = new StringBuilder();
            boolean inImportSection = false;
            
            for (String line : lines) {
                String trimmedLine = line.trim();
                if (trimmedLine.startsWith("import ")) {
                    inImportSection = true;
                    continue;
                }
                if (inImportSection && (trimmedLine.startsWith("public ") || trimmedLine.startsWith("class ") || 
                    trimmedLine.startsWith("interface ") || trimmedLine.startsWith("@"))) {
                    inImportSection = false;
                }
                if (!inImportSection) {
                    codeWithoutImports.append(line).append("\n");
                }
            }
            
            // 提取可能的类型名称
            extractTypeNames(codeWithoutImports.toString(), usedTypes);
        }
        
        /**
         * 从代码字符串中提取类型名称
         */
        private void extractTypeNames(String code, Set<String> usedTypes) {
            // 匹配Java标识符模式 - 以大写字母开头的标识符
            Pattern identifierPattern = Pattern.compile("\\b[A-Z][a-zA-Z0-9_]*\\b");
            java.util.regex.Matcher matcher = identifierPattern.matcher(code);
            
            while (matcher.find()) {
                String identifier = matcher.group();
                if (!BUILT_IN_TYPES.contains(identifier)) {
                    usedTypes.add(identifier);
                }
            }
            
            // 匹配注解模式
            Pattern annotationPattern = Pattern.compile("@[A-Z][a-zA-Z0-9_]*");
            matcher = annotationPattern.matcher(code);
            
            while (matcher.find()) {
                String annotation = matcher.group();
                usedTypes.add(annotation);
                usedTypes.add(annotation.substring(1)); // 去掉@符号
            }
            
            // 匹配完全限定名模式
            Pattern fqnPattern = Pattern.compile("\\b[a-z][a-zA-Z0-9_]*(?:\\.[a-zA-Z0-9_]+)+\\b");
            matcher = fqnPattern.matcher(code);
            
            while (matcher.find()) {
                String fqn = matcher.group();
                usedTypes.add(fqn);
                
                // 也添加类名部分
                int lastDot = fqn.lastIndexOf('.');
                if (lastDot > 0) {
                    String className = fqn.substring(lastDot + 1);
                    usedTypes.add(className);
                }
            }
            
            // 匹配泛型中的类型
            Pattern genericPattern = Pattern.compile("<\\s*([A-Z][a-zA-Z0-9_]*)");
            matcher = genericPattern.matcher(code);
            
            while (matcher.find()) {
                String genericType = matcher.group(1);
                if (!BUILT_IN_TYPES.contains(genericType)) {
                    usedTypes.add(genericType);
                }
            }
            
            // 匹配异常类型
            Pattern exceptionPattern = Pattern.compile("throws\\s+([A-Z][a-zA-Z0-9_]*)");
            matcher = exceptionPattern.matcher(code);
            
            while (matcher.find()) {
                String exceptionType = matcher.group(1);
                usedTypes.add(exceptionType);
            }
            
            // 匹配new关键字后的类型
            Pattern newPattern = Pattern.compile("new\\s+([A-Z][a-zA-Z0-9_]*)");
            matcher = newPattern.matcher(code);
            
            while (matcher.find()) {
                String newType = matcher.group(1);
                usedTypes.add(newType);
            }
            
            // 匹配静态方法和字段的使用 - 不带类名前缀的标识符
            Pattern staticUsagePattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*[\\(\\.]");
            matcher = staticUsagePattern.matcher(code);
            
            while (matcher.find()) {
                String identifier = matcher.group(1);
                // 排除Java关键字和常见方法名
                if (!isJavaKeyword(identifier) && !isCommonMethod(identifier)) {
                    usedTypes.add(identifier);
                }
            }
            
            // 匹配单独使用的标识符（如常量）
            Pattern constantPattern = Pattern.compile("\\b([A-Z_][A-Z0-9_]*)\\b");
            matcher = constantPattern.matcher(code);
            
            while (matcher.find()) {
                String constant = matcher.group(1);
                if (!BUILT_IN_TYPES.contains(constant)) {
                    usedTypes.add(constant);
                }
            }
        }
        
        private boolean isJavaKeyword(String identifier) {
            Set<String> keywords = new HashSet<String>() {{
                add("if"); add("else"); add("for"); add("while"); add("do"); add("switch");
                add("case"); add("default"); add("break"); add("continue"); add("return");
                add("try"); add("catch"); add("finally"); add("throw"); add("throws");
                add("public"); add("private"); add("protected"); add("static"); add("final");
                add("abstract"); add("synchronized"); add("native"); add("strictfp");
                add("class"); add("interface"); add("extends"); add("implements");
                add("import"); add("package"); add("new"); add("this"); add("super");
                add("null"); add("true"); add("false"); add("void");
            }};
            return keywords.contains(identifier);
        }
        
        private boolean isCommonMethod(String identifier) {
            Set<String> commonMethods = new HashSet<String>() {{
                add("println"); add("print"); add("equals"); add("hashCode"); add("toString");
                add("length"); add("size"); add("isEmpty"); add("contains"); add("get");
                add("set"); add("add"); add("remove"); add("clear"); add("iterator");
            }};
            return commonMethods.contains(identifier);
        }
    }
}