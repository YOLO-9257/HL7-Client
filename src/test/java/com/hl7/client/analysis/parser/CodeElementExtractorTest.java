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
 * 代码元素提取器测试
 */
public class CodeElementExtractorTest {

    private CodeElementExtractor extractor;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        extractor = new CodeElementExtractor();
    }

    @Test
    void testExtractMethods() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public void publicMethod() {}\n" +
            "    private void privateMethod() {}\n" +
            "    protected void protectedMethod() {}\n" +
            "    static void staticMethod() {}\n" +
            "    public static void publicStaticMethod() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        List<ParsedMethod> methods = extractor.extractMethods(testFile.getAbsolutePath());
        
        assertEquals(5, methods.size());
        
        // 验证方法名称
        assertTrue(methods.stream().anyMatch(m -> "publicMethod".equals(m.getName())));
        assertTrue(methods.stream().anyMatch(m -> "privateMethod".equals(m.getName())));
        assertTrue(methods.stream().anyMatch(m -> "protectedMethod".equals(m.getName())));
        assertTrue(methods.stream().anyMatch(m -> "staticMethod".equals(m.getName())));
        assertTrue(methods.stream().anyMatch(m -> "publicStaticMethod".equals(m.getName())));
    }

    @Test
    void testExtractFields() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public String publicField;\n" +
            "    private String privateField;\n" +
            "    protected String protectedField;\n" +
            "    static String staticField;\n" +
            "    public static final String CONSTANT = \"test\";\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        List<ParsedField> fields = extractor.extractFields(testFile.getAbsolutePath());
        
        assertEquals(5, fields.size());
        
        // 验证字段名称
        assertTrue(fields.stream().anyMatch(f -> "publicField".equals(f.getName())));
        assertTrue(fields.stream().anyMatch(f -> "privateField".equals(f.getName())));
        assertTrue(fields.stream().anyMatch(f -> "protectedField".equals(f.getName())));
        assertTrue(fields.stream().anyMatch(f -> "staticField".equals(f.getName())));
        assertTrue(fields.stream().anyMatch(f -> "CONSTANT".equals(f.getName())));
    }

    @Test
    void testExtractClasses() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class OuterClass {\n" +
            "\n" +
            "    public class InnerClass {\n" +
            "        private String innerField;\n" +
            "    }\n" +
            "\n" +
            "    private static class StaticInnerClass {\n" +
            "        private String staticInnerField;\n" +
            "    }\n" +
            "}";
        
        File testFile = createTempJavaFile("OuterClass.java", javaCode);
        List<ParsedClass> classes = extractor.extractClasses(testFile.getAbsolutePath());
        
        assertEquals(1, classes.size()); // Only top-level class is extracted
        assertEquals("OuterClass", classes.get(0).getName());
    }

    @Test
    void testExtractImports() throws Exception {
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
        List<ParsedImport> imports = extractor.extractImports(testFile.getAbsolutePath());
        
        assertEquals(5, imports.size());
        
        // 验证导入语句
        assertTrue(imports.stream().anyMatch(i -> "List".equals(i.getClassName())));
        assertTrue(imports.stream().anyMatch(i -> "ArrayList".equals(i.getClassName())));
        assertTrue(imports.stream().anyMatch(i -> i.isWildcard()));
        assertTrue(imports.stream().anyMatch(i -> i.isStatic()));
    }

    @Test
    void testExtractPrivateMethods() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public void publicMethod() {}\n" +
            "    private void privateMethod1() {}\n" +
            "    private void privateMethod2() {}\n" +
            "    protected void protectedMethod() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        List<ParsedMethod> privateMethods = extractor.extractPrivateMethods(testFile.getAbsolutePath());
        
        assertEquals(2, privateMethods.size());
        assertTrue(privateMethods.stream().allMatch(ParsedMethod::isPrivate));
        assertTrue(privateMethods.stream().anyMatch(m -> "privateMethod1".equals(m.getName())));
        assertTrue(privateMethods.stream().anyMatch(m -> "privateMethod2".equals(m.getName())));
    }

    @Test
    void testExtractStaticMethods() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public void instanceMethod() {}\n" +
            "    public static void staticMethod1() {}\n" +
            "    private static void staticMethod2() {}\n" +
            "    protected static void staticMethod3() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        List<ParsedMethod> staticMethods = extractor.extractStaticMethods(testFile.getAbsolutePath());
        
        assertEquals(3, staticMethods.size());
        assertTrue(staticMethods.stream().allMatch(ParsedMethod::isStatic));
        assertTrue(staticMethods.stream().anyMatch(m -> "staticMethod1".equals(m.getName())));
        assertTrue(staticMethods.stream().anyMatch(m -> "staticMethod2".equals(m.getName())));
        assertTrue(staticMethods.stream().anyMatch(m -> "staticMethod3".equals(m.getName())));
    }

    @Test
    void testExtractPrivateFields() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public String publicField;\n" +
            "    private String privateField1;\n" +
            "    private String privateField2;\n" +
            "    protected String protectedField;\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        List<ParsedField> privateFields = extractor.extractPrivateFields(testFile.getAbsolutePath());
        
        assertEquals(2, privateFields.size());
        assertTrue(privateFields.stream().allMatch(ParsedField::isPrivate));
        assertTrue(privateFields.stream().anyMatch(f -> "privateField1".equals(f.getName())));
        assertTrue(privateFields.stream().anyMatch(f -> "privateField2".equals(f.getName())));
    }

    @Test
    void testExtractStaticImports() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import java.util.List;\n" +
            "import static java.lang.System.out;\n" +
            "import static java.util.Collections.sort;\n" +
            "import static java.util.Collections.*;\n" +
            "\n" +
            "public class TestClass {\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        List<ParsedImport> staticImports = extractor.extractStaticImports(testFile.getAbsolutePath());
        
        assertEquals(3, staticImports.size());
        assertTrue(staticImports.stream().allMatch(ParsedImport::isStatic));
        assertTrue(staticImports.stream().anyMatch(i -> "out".equals(i.getClassName())));
        assertTrue(staticImports.stream().anyMatch(i -> "sort".equals(i.getClassName())));
    }

    @Test
    void testExtractWildcardImports() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "import java.util.List;\n" +
            "import java.util.*;\n" +
            "import java.io.*;\n" +
            "import static java.util.Collections.*;\n" +
            "\n" +
            "public class TestClass {\n" +
            "}";
        
        File testFile = createTempJavaFile("TestClass.java", javaCode);
        List<ParsedImport> wildcardImports = extractor.extractWildcardImports(testFile.getAbsolutePath());
        
        assertEquals(3, wildcardImports.size());
        assertTrue(wildcardImports.stream().allMatch(ParsedImport::isWildcard));
        assertTrue(wildcardImports.stream().anyMatch(i -> "java.util".equals(i.getPackageName())));
        assertTrue(wildcardImports.stream().anyMatch(i -> "java.io".equals(i.getPackageName())));
    }

    @Test
    void testExtractInterfaces() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public interface TestInterface {\n" +
            "    void method();\n" +
            "}\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public void method() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestInterface.java", javaCode);
        List<ParsedClass> interfaces = extractor.extractInterfaces(testFile.getAbsolutePath());
        
        assertEquals(1, interfaces.size());
        assertTrue(interfaces.get(0).isInterface());
        assertEquals("TestInterface", interfaces.get(0).getName());
    }

    @Test
    void testExtractEnums() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public enum TestEnum {\n" +
            "    VALUE1, VALUE2, VALUE3;\n" +
            "}\n" +
            "\n" +
            "public class TestClass {\n" +
            "    public void method() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("TestEnum.java", javaCode);
        List<ParsedClass> enums = extractor.extractEnums(testFile.getAbsolutePath());
        
        assertEquals(1, enums.size());
        assertTrue(enums.get(0).isEnum());
        assertEquals("TestEnum", enums.get(0).getName());
    }

    @Test
    void testExtractAbstractClasses() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public abstract class AbstractTestClass {\n" +
            "    public abstract void abstractMethod();\n" +
            "    public void concreteMethod() {}\n" +
            "}\n" +
            "\n" +
            "public class ConcreteClass extends AbstractTestClass {\n" +
            "    public void abstractMethod() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("AbstractTestClass.java", javaCode);
        List<ParsedClass> abstractClasses = extractor.extractAbstractClasses(testFile.getAbsolutePath());
        
        assertEquals(1, abstractClasses.size());
        assertTrue(abstractClasses.get(0).isAbstract());
        assertEquals("AbstractTestClass", abstractClasses.get(0).getName());
    }

    @Test
    void testGetParseStatistics() throws Exception {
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
        JavaParseResult.ParseStatistics stats = extractor.getParseStatistics(testFile.getAbsolutePath());
        
        assertEquals(2, stats.getImportCount());
        assertEquals(1, stats.getClassCount());
        assertEquals(3, stats.getMethodCount());
        assertEquals(2, stats.getFieldCount());
        assertEquals(testFile.getAbsolutePath(), stats.getFilePath());
    }

    @Test
    void testExtractFromEmptyClass() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class EmptyClass {\n" +
            "}";
        
        File testFile = createTempJavaFile("EmptyClass.java", javaCode);
        
        List<ParsedMethod> methods = extractor.extractMethods(testFile.getAbsolutePath());
        List<ParsedField> fields = extractor.extractFields(testFile.getAbsolutePath());
        List<ParsedClass> classes = extractor.extractClasses(testFile.getAbsolutePath());
        
        assertEquals(0, methods.size());
        assertEquals(0, fields.size());
        assertEquals(1, classes.size());
        assertEquals("EmptyClass", classes.get(0).getName());
    }

    @Test
    void testExtractFromFileWithMultipleClasses() throws Exception {
        String javaCode = "package com.example.test;\n" +
            "\n" +
            "public class FirstClass {\n" +
            "    private String field1;\n" +
            "    public void method1() {}\n" +
            "}\n" +
            "\n" +
            "class SecondClass {\n" +
            "    private int field2;\n" +
            "    private void method2() {}\n" +
            "}";
        
        File testFile = createTempJavaFile("MultipleClasses.java", javaCode);
        
        List<ParsedMethod> methods = extractor.extractMethods(testFile.getAbsolutePath());
        List<ParsedField> fields = extractor.extractFields(testFile.getAbsolutePath());
        List<ParsedClass> classes = extractor.extractClasses(testFile.getAbsolutePath());
        
        assertEquals(2, methods.size());
        assertEquals(2, fields.size());
        assertEquals(2, classes.size());
        
        assertTrue(methods.stream().anyMatch(m -> "method1".equals(m.getName())));
        assertTrue(methods.stream().anyMatch(m -> "method2".equals(m.getName())));
        assertTrue(fields.stream().anyMatch(f -> "field1".equals(f.getName())));
        assertTrue(fields.stream().anyMatch(f -> "field2".equals(f.getName())));
    }

    @Test
    void testExtractFromNonExistentFile() {
        assertThrows(JavaParseException.class, () -> {
            extractor.extractMethods("nonexistent-file.java");
        });
        
        assertThrows(JavaParseException.class, () -> {
            extractor.extractFields("nonexistent-file.java");
        });
        
        assertThrows(JavaParseException.class, () -> {
            extractor.extractClasses("nonexistent-file.java");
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
}