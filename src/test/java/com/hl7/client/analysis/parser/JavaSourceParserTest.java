package com.hl7.client.analysis.parser;

import com.hl7.client.analysis.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Java源代码解析器测试
 */
public class JavaSourceParserTest {

    private JavaSourceParser parser;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        parser = new JavaSourceParser();
    }

    @Test
    void testParseSimpleClass() throws Exception {
        // 创建测试Java文件
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import java.util.List;\n" +
            "import java.util.ArrayList;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    private String name;\n" +
            "    private int age;\n" +
            "\n" +
            "    public TestClass(String name, int age) {\n" +
            "        this.name = name;\n" +
            "        this.age = age;\n" +
            "    }\n" +
            "\n" +
            "    public String getName() {\n" +
            "        return name;\n" +
            "    }\n" +
            "\n" +
            "    private void privateMethod() {\n" +
            "        // private method\n" +
            "    }\n" +
            "\n" +
            "    public static void staticMethod() {\n" +
            "        // static method\n" +
            "    }\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        
        // 解析文件
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        // 验证解析结果
        assertTrue(result.isParseSuccessful());
        assertEquals("com.example.test", result.getPackageName());
        assertEquals(2, result.getImports().size());
        assertEquals(1, result.getClasses().size());
        
        ParsedClass parsedClass = result.getClasses().get(0);
        assertEquals("TestClass", parsedClass.getName());
        assertEquals("com.example.test", parsedClass.getPackageName());
        assertEquals(3, parsedClass.getMethods().size()); // constructor + 3 methods
        assertEquals(2, parsedClass.getFields().size());
    }

    @Test
    void testParseInterface() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import java.util.List;\n" +
            "\n" +
            "public interface TestInterface {\n" +
            "    String CONSTANT = \"test\";\n" +
            "\n" +
            "    void method1();\n" +
            "    String method2(int param);\n" +
            "\n" +
            "    default void defaultMethod() {\n" +
            "        // default implementation\n" +
            "    }\n" +
            "\n" +
            "    static void staticMethod() {\n" +
            "        // static method\n" +
            "    }\n" +
            "}";
        
        File testFile = createTempJavaFile("TestInterface.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        assertTrue(result.isParseSuccessful());
        assertEquals(1, result.getClasses().size());
        
        ParsedClass parsedInterface = result.getClasses().get(0);
        assertTrue(parsedInterface.isInterface());
        assertEquals("TestInterface", parsedInterface.getName());
        assertEquals(4, parsedInterface.getMethods().size()); // method1, method2, defaultMethod, staticMethod
        assertEquals(1, parsedInterface.getFields().size());
    }

    @Test
    void testParseEnum() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public enum TestEnum {\n" +
            "    VALUE1(\"value1\"),\n" +
            "    VALUE2(\"value2\"),\n" +
            "    VALUE3(\"value3\");\n" +
            "\n" +
            "    private final String value;\n" +
            "\n" +
            "    TestEnum(String value) {\n" +
            "        this.value = value;\n" +
            "    }\n" +
            "\n" +
            "    public String getValue() {\n" +
            "        return value;\n" +
            "    }\n" +
            "}";
        
        File testFile = createTempJavaFile("TestEnum.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        assertTrue(result.isParseSuccessful());
        assertEquals(1, result.getClasses().size());
        
        ParsedClass parsedEnum = result.getClasses().get(0);
        assertTrue(parsedEnum.isEnum());
        assertEquals("TestEnum", parsedEnum.getName());
        assertEquals(1, parsedEnum.getMethods().size()); // constructor + getter
        assertEquals(1, parsedEnum.getFields().size());
    }

    @Test
    void testParseMethodModifiers() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public abstract class TestClass {\n" +
            "    public void publicMethod() {}\n" +
            "    private void privateMethod() {}\n" +
            "    protected void protectedMethod() {}\n" +
            "    static void packagePrivateStaticMethod() {}\n" +
            "    public static void publicStaticMethod() {}\n" +
            "    private static void privateStaticMethod() {}\n" +
            "    public final void finalMethod() {}\n" +
            "    public abstract void abstractMethod();\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        assertTrue(result.isParseSuccessful());
        ParsedClass parsedClass = result.getClasses().get(0);
        List<ParsedMethod> methods = parsedClass.getMethods();
        
        // 验证方法修饰符
        ParsedMethod publicMethod = findMethodByName(methods, "publicMethod");
        assertNotNull(publicMethod);
        assertTrue(publicMethod.getModifiers().contains("public"));
        assertFalse(publicMethod.isPrivate());
        
        ParsedMethod privateMethod = findMethodByName(methods, "privateMethod");
        assertNotNull(privateMethod);
        assertTrue(privateMethod.isPrivate());
        
        ParsedMethod staticMethod = findMethodByName(methods, "publicStaticMethod");
        assertNotNull(staticMethod);
        assertTrue(staticMethod.isStatic());
        assertTrue(staticMethod.getModifiers().contains("static"));
    }

    @Test
    void testParseFieldModifiers() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public String publicField;\n" +
            "    private String privateField;\n" +
            "    protected String protectedField;\n" +
            "    static String staticField;\n" +
            "    public static final String CONSTANT = \"test\";\n" +
            "    private final String finalField = \"final\";\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        assertTrue(result.isParseSuccessful());
        ParsedClass parsedClass = result.getClasses().get(0);
        List<ParsedField> fields = parsedClass.getFields();
        
        assertEquals(6, fields.size());
        
        // 验证字段修饰符
        ParsedField privateField = findFieldByName(fields, "privateField");
        assertNotNull(privateField);
        assertTrue(privateField.isPrivate());
        
        ParsedField staticField = findFieldByName(fields, "staticField");
        assertNotNull(staticField);
        assertTrue(staticField.isStatic());
        
        ParsedField constantField = findFieldByName(fields, "CONSTANT");
        assertNotNull(constantField);
        assertTrue(constantField.isStatic());
        assertTrue(constantField.isFinal());
        assertEquals("\"test\"", constantField.getInitialValue());
    }

    @Test
    void testParseImports() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import java.util.List;\n" +
            "import java.util.ArrayList;\n" +
            "import java.util.*;\n" +
            "import static java.lang.System.out;\n" +
            "import static java.util.Collections.*;\n" +
            "\n" +
            "public class TestClass {\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        assertTrue(result.isParseSuccessful());
        List<ParsedImport> imports = result.getImports();
        assertEquals(5, imports.size());
        
        // 验证普通导入
        ParsedImport listImport = findImportByClass(imports, "List");
        assertNotNull(listImport);
        assertEquals("java.util", listImport.getPackageName());
        assertFalse(listImport.isStatic());
        assertFalse(listImport.isWildcard());
        
        // 验证通配符导入
        ParsedImport wildcardImport = findImportByPackage(imports, "java.util");
        assertNotNull(wildcardImport);
        assertTrue(wildcardImport.isWildcard());
        
        // 验证静态导入
        ParsedImport staticImport = findImportByClass(imports, "out");
        assertNotNull(staticImport);
        assertTrue(staticImport.isStatic());
        assertEquals("java.lang.System", staticImport.getPackageName());
    }

    @Test
    void testParseInheritance() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import java.util.List;\n" +
            "\n" +
            "public class TestClass extends BaseClass implements Interface1, Interface2 {\n" +
            "    public void method() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        assertTrue(result.isParseSuccessful());
        ParsedClass parsedClass = result.getClasses().get(0);
        
        assertEquals("BaseClass", parsedClass.getSuperClass());
        assertNotNull(parsedClass.getInterfaces());
        assertEquals(2, parsedClass.getInterfaces().size());
        assertTrue(parsedClass.getInterfaces().contains("Interface1"));
        assertTrue(parsedClass.getInterfaces().contains("Interface2"));
    }

    @Test
    void testParseAnnotations() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import org.springframework.stereotype.Service;\n" +
            "import org.springframework.beans.factory.annotation.Autowired;\n" +
            "\n" +
            "@Service\n" +
            "@SuppressWarnings(\"unchecked\")\n" +
            "public class TestClass {\n" +
            "\n" +
            "    @Autowired\n" +
            "    private String field;\n" +
            "\n" +
            "    @Override\n" +
            "    @Deprecated\n" +
            "    public void method() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        assertTrue(result.isParseSuccessful());
        ParsedClass parsedClass = result.getClasses().get(0);
        
        // 验证类注解
        assertNotNull(parsedClass.getAnnotations());
        assertEquals(2, parsedClass.getAnnotations().size());
        assertTrue(parsedClass.getAnnotations().contains("Service"));
        assertTrue(parsedClass.getAnnotations().contains("SuppressWarnings"));
        
        // 验证字段注解
        ParsedField field = parsedClass.getFields().get(0);
        assertNotNull(field.getAnnotations());
        assertTrue(field.getAnnotations().contains("Autowired"));
        
        // 验证方法注解
        ParsedMethod method = parsedClass.getMethods().get(0);
        assertNotNull(method.getAnnotations());
        assertEquals(2, method.getAnnotations().size());
        assertTrue(method.getAnnotations().contains("Override"));
        assertTrue(method.getAnnotations().contains("Deprecated"));
    }

    @Test
    void testParseStatistics() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import java.util.List;\n" +
            "import java.util.Map;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    private String field1;\n" +
            "    private int field2;\n" +
            "\n" +
            "    public void method1() {}\n" +
            "    private void method2() {}\n" +
            "    public static void method3() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        JavaParseResult result = parser.parseFile(testFile.getAbsolutePath());
        
        JavaParseResult.ParseStatistics stats = result.getStatistics();
        assertEquals(2, stats.getImportCount());
        assertEquals(1, stats.getClassCount());
        assertEquals(3, stats.getMethodCount());
        assertEquals(2, stats.getFieldCount());
    }

    @Test
    void testParseFileNotFound() {
        assertThrows(JavaParseException.class, () -> {
            parser.parseFile("nonexistent-file.java");
        });
    }

    @Test
    void testParseInvalidJavaCode() throws Exception {
        String invalidJavaCode = "package com.example.test;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    // 语法错误：缺少方法体的大括号\n" +
            "    public void method()\n" +
            "}";
        
        File testFile = createTempJavaFile("InvalidClass.java", invalidJavaCode);
        
        assertThrows(JavaParseException.class, () -> {
            parser.parseFile(testFile.getAbsolutePath());
        });
    }

    // 辅助方法
    private File createTempJavaFile(String fileName, String content) throws IOException {
        File file = tempDir.resolve(fileName).toFile();
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
        return file;
    }

    private ParsedMethod findMethodByName(List<ParsedMethod> methods, String name) {
        return methods.stream()
                .filter(method -> name.equals(method.getName()))
                .findFirst()
                .orElse(null);
    }

    private ParsedField findFieldByName(List<ParsedField> fields, String name) {
        return fields.stream()
                .filter(field -> name.equals(field.getName()))
                .findFirst()
                .orElse(null);
    }

    private ParsedImport findImportByClass(List<ParsedImport> imports, String className) {
        return imports.stream()
                .filter(imp -> className.equals(imp.getClassName()))
                .findFirst()
                .orElse(null);
    }

    private ParsedImport findImportByPackage(List<ParsedImport> imports, String packageName) {
        return imports.stream()
                .filter(imp -> packageName.equals(imp.getPackageName()) && imp.isWildcard())
                .findFirst()
                .orElse(null);
    }
}