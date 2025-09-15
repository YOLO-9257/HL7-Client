package com.hl7.client.analysis.parser;

import com.hl7.client.analysis.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 代码元素提取器
 * 提供高级接口用于提取特定类型的代码元素
 */
public class CodeElementExtractor {
    
    private final JavaSourceParser parser;
    
    public CodeElementExtractor() {
        this.parser = new JavaSourceParser();
    }
    
    public CodeElementExtractor(JavaSourceParser parser) {
        this.parser = parser;
    }
    
    /**
     * 提取文件中的所有方法
     * @param filePath 文件路径
     * @return 方法列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedMethod> extractMethods(String filePath) throws JavaParseException {
        JavaParseResult result = parser.parseFile(filePath);
        List<ParsedMethod> methods = new ArrayList<>();
        
        if (result.getClasses() != null) {
            for (ParsedClass clazz : result.getClasses()) {
                if (clazz.getMethods() != null) {
                    methods.addAll(clazz.getMethods());
                }
            }
        }
        
        return methods;
    }
    
    /**
     * 提取文件中的所有字段
     * @param filePath 文件路径
     * @return 字段列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedField> extractFields(String filePath) throws JavaParseException {
        JavaParseResult result = parser.parseFile(filePath);
        List<ParsedField> fields = new ArrayList<>();
        
        if (result.getClasses() != null) {
            for (ParsedClass clazz : result.getClasses()) {
                if (clazz.getFields() != null) {
                    fields.addAll(clazz.getFields());
                }
            }
        }
        
        return fields;
    }
    
    /**
     * 提取文件中的所有类
     * @param filePath 文件路径
     * @return 类列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedClass> extractClasses(String filePath) throws JavaParseException {
        JavaParseResult result = parser.parseFile(filePath);
        return result.getClasses() != null ? result.getClasses() : new ArrayList<>();
    }
    
    /**
     * 提取文件中的所有导入语句
     * @param filePath 文件路径
     * @return 导入语句列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedImport> extractImports(String filePath) throws JavaParseException {
        JavaParseResult result = parser.parseFile(filePath);
        return result.getImports() != null ? result.getImports() : new ArrayList<>();
    }
    
    /**
     * 提取私有方法
     * @param filePath 文件路径
     * @return 私有方法列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedMethod> extractPrivateMethods(String filePath) throws JavaParseException {
        return extractMethods(filePath).stream()
                .filter(ParsedMethod::isPrivate)
                .collect(Collectors.toList());
    }
    
    /**
     * 提取静态方法
     * @param filePath 文件路径
     * @return 静态方法列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedMethod> extractStaticMethods(String filePath) throws JavaParseException {
        return extractMethods(filePath).stream()
                .filter(ParsedMethod::isStatic)
                .collect(Collectors.toList());
    }
    
    /**
     * 提取私有字段
     * @param filePath 文件路径
     * @return 私有字段列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedField> extractPrivateFields(String filePath) throws JavaParseException {
        return extractFields(filePath).stream()
                .filter(ParsedField::isPrivate)
                .collect(Collectors.toList());
    }
    
    /**
     * 提取静态导入
     * @param filePath 文件路径
     * @return 静态导入列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedImport> extractStaticImports(String filePath) throws JavaParseException {
        return extractImports(filePath).stream()
                .filter(ParsedImport::isStatic)
                .collect(Collectors.toList());
    }
    
    /**
     * 提取通配符导入
     * @param filePath 文件路径
     * @return 通配符导入列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedImport> extractWildcardImports(String filePath) throws JavaParseException {
        return extractImports(filePath).stream()
                .filter(ParsedImport::isWildcard)
                .collect(Collectors.toList());
    }
    
    /**
     * 提取接口
     * @param filePath 文件路径
     * @return 接口列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedClass> extractInterfaces(String filePath) throws JavaParseException {
        return extractClasses(filePath).stream()
                .filter(ParsedClass::isInterface)
                .collect(Collectors.toList());
    }
    
    /**
     * 提取枚举
     * @param filePath 文件路径
     * @return 枚举列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedClass> extractEnums(String filePath) throws JavaParseException {
        return extractClasses(filePath).stream()
                .filter(ParsedClass::isEnum)
                .collect(Collectors.toList());
    }
    
    /**
     * 提取抽象类
     * @param filePath 文件路径
     * @return 抽象类列表
     * @throws JavaParseException 解析异常
     */
    public List<ParsedClass> extractAbstractClasses(String filePath) throws JavaParseException {
        return extractClasses(filePath).stream()
                .filter(ParsedClass::isAbstract)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取解析统计信息
     * @param filePath 文件路径
     * @return 统计信息
     * @throws JavaParseException 解析异常
     */
    public JavaParseResult.ParseStatistics getParseStatistics(String filePath) throws JavaParseException {
        JavaParseResult result = parser.parseFile(filePath);
        return result.getStatistics();
    }
}