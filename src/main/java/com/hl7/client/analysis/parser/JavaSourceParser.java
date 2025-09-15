package com.hl7.client.analysis.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.type.Type;
import com.hl7.client.analysis.model.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Java源代码解析器
 * 基于JavaParser实现AST解析功能
 */
public class JavaSourceParser {
    
    private final JavaParser javaParser;
    
    public JavaSourceParser() {
        this.javaParser = new JavaParser();
    }
    
    /**
     * 解析Java源文件
     * @param filePath 文件路径
     * @return 解析结果
     * @throws JavaParseException 解析异常
     */
    public JavaParseResult parseFile(String filePath) throws JavaParseException {
        try {
            File file = new File(filePath);
            ParseResult<CompilationUnit> parseResult = javaParser.parse(file);
            
            if (!parseResult.isSuccessful()) {
                throw new JavaParseException("Failed to parse file: " + filePath + 
                    ". Errors: " + parseResult.getProblems());
            }
            
            CompilationUnit cu = parseResult.getResult().orElse(null);
            if (cu == null) {
                throw new JavaParseException("No compilation unit found for file: " + filePath);
            }
            
            return parseCompilationUnit(cu, filePath);
            
        } catch (FileNotFoundException e) {
            throw new JavaParseException("File not found: " + filePath, e);
        } catch (Exception e) {
            throw new JavaParseException("Error parsing file: " + filePath, e);
        }
    }
    
    /**
     * 解析编译单元
     */
    private JavaParseResult parseCompilationUnit(CompilationUnit cu, String filePath) {
        JavaParseResult result = new JavaParseResult(filePath);
        
        // 解析包声明
        cu.getPackageDeclaration().ifPresent(pkg -> 
            result.setPackageName(pkg.getNameAsString()));
        
        // 解析导入语句
        List<ParsedImport> imports = cu.getImports().stream()
            .map(this::parseImport)
            .collect(Collectors.toList());
        result.setImports(imports);
        
        // 解析类、接口、枚举
        List<ParsedClass> classes = new ArrayList<>();
        cu.getTypes().forEach(typeDeclaration -> {
            ParsedClass parsedClass = parseTypeDeclaration(typeDeclaration, result.getPackageName());
            if (parsedClass != null) {
                classes.add(parsedClass);
            }
        });
        result.setClasses(classes);
        
        return result;
    }
    
    /**
     * 解析导入语句
     */
    private ParsedImport parseImport(ImportDeclaration importDecl) {
        String importStatement = importDecl.toString().trim();
        int lineNumber = importDecl.getBegin().map(pos -> pos.line).orElse(0);
        return new ParsedImport(importStatement, lineNumber);
    }
    
    /**
     * 解析类型声明（类、接口、枚举）
     */
    private ParsedClass parseTypeDeclaration(TypeDeclaration<?> typeDecl, String packageName) {
        String className = typeDecl.getNameAsString();
        Set<String> modifiers = typeDecl.getModifiers().stream()
            .map(Modifier::getKeyword)
            .map(Modifier.Keyword::asString)
            .collect(Collectors.toSet());
        
        int lineNumber = typeDecl.getBegin().map(pos -> pos.line).orElse(0);
        
        // 添加类型标识符
        if (typeDecl.isClassOrInterfaceDeclaration()) {
            ClassOrInterfaceDeclaration classDecl = typeDecl.asClassOrInterfaceDeclaration();
            if (classDecl.isInterface()) {
                modifiers.add("interface");
            }
        } else if (typeDecl.isEnumDeclaration()) {
            modifiers.add("enum");
        }
        
        ParsedClass parsedClass = new ParsedClass(className, packageName, modifiers, lineNumber);
        
        // 解析继承关系
        if (typeDecl.isClassOrInterfaceDeclaration()) {
            ClassOrInterfaceDeclaration classDecl = typeDecl.asClassOrInterfaceDeclaration();
            
            // 父类
            classDecl.getExtendedTypes().stream()
                .findFirst()
                .ifPresent(extendedType -> parsedClass.setSuperClass(extendedType.getNameAsString()));
            
            // 实现的接口
            List<String> interfaces = classDecl.getImplementedTypes().stream()
                .map(Type::asString)
                .collect(Collectors.toList());
            parsedClass.setInterfaces(interfaces);
        }
        
        // 解析注解
        List<String> annotations = typeDecl.getAnnotations().stream()
            .map(annotation -> annotation.getNameAsString())
            .collect(Collectors.toList());
        parsedClass.setAnnotations(annotations);
        
        // 解析方法
        List<ParsedMethod> methods = typeDecl.getMethods().stream()
            .map(method -> parseMethod(method, className))
            .collect(Collectors.toList());
        parsedClass.setMethods(methods);
        
        // 解析字段
        List<ParsedField> fields = new ArrayList<>();
        typeDecl.getFields().forEach(field -> {
            field.getVariables().forEach(variable -> {
                ParsedField parsedField = parseField(field, variable, className);
                fields.add(parsedField);
            });
        });
        parsedClass.setFields(fields);
        
        return parsedClass;
    }
    
    /**
     * 解析方法
     */
    private ParsedMethod parseMethod(MethodDeclaration method, String className) {
        String methodName = method.getNameAsString();
        String returnType = method.getType().asString();
        
        List<String> parameters = method.getParameters().stream()
            .map(param -> param.getType().asString() + " " + param.getNameAsString())
            .collect(Collectors.toList());
        
        Set<String> modifiers = method.getModifiers().stream()
            .map(Modifier::getKeyword)
            .map(Modifier.Keyword::asString)
            .collect(Collectors.toSet());
        
        int lineNumber = method.getBegin().map(pos -> pos.line).orElse(0);
        
        ParsedMethod parsedMethod = new ParsedMethod(methodName, returnType, parameters, 
                                                   modifiers, lineNumber, className);
        
        // 解析注解
        List<String> annotations = method.getAnnotations().stream()
            .map(annotation -> annotation.getNameAsString())
            .collect(Collectors.toList());
        parsedMethod.setAnnotations(annotations);
        
        return parsedMethod;
    }
    
    /**
     * 解析字段
     */
    private ParsedField parseField(FieldDeclaration field, VariableDeclarator variable, String className) {
        String fieldName = variable.getNameAsString();
        String fieldType = field.getElementType().asString();
        
        Set<String> modifiers = field.getModifiers().stream()
            .map(Modifier::getKeyword)
            .map(Modifier.Keyword::asString)
            .collect(Collectors.toSet());
        
        int lineNumber = field.getBegin().map(pos -> pos.line).orElse(0);
        
        ParsedField parsedField = new ParsedField(fieldName, fieldType, modifiers, lineNumber, className);
        
        // 解析初始值
        variable.getInitializer().ifPresent(init -> 
            parsedField.setInitialValue(init.toString()));
        
        // 解析注解
        List<String> annotations = field.getAnnotations().stream()
            .map(annotation -> annotation.getNameAsString())
            .collect(Collectors.toList());
        parsedField.setAnnotations(annotations);
        
        return parsedField;
    }
}