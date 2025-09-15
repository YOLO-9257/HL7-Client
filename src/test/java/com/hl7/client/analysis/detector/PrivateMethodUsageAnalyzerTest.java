package com.hl7.client.analysis.detector;

import com.hl7.client.analysis.model.UnusedElement;
import com.hl7.client.analysis.parser.JavaParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 私有方法使用情况分析器测试
 */
class PrivateMethodUsageAnalyzerTest {
    
    private PrivateMethodUsageAnalyzer analyzer;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        analyzer = new PrivateMethodUsageAnalyzer();
    }
    
    private void writeStringToFile(Path path, String content) throws IOException {
        try (java.io.FileWriter writer = new java.io.FileWriter(path.toFile())) {
            writer.write(content);
        }
    }
    
    @Test
    void testFindUnusedPrivateMethod() throws IOException, JavaParseException {
        // 创建测试Java文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void publicMethod() {\n" +
                "        usedPrivateMethod();\n" +
                "    }\n" +
                "    \n" +
                "    private void usedPrivateMethod() {\n" +
                "        System.out.println(\"This method is used\");\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedPrivateMethod() {\n" +
                "        System.out.println(\"This method is not used\");\n" +
                "    }\n" +
                "    \n" +
                "    private static void unusedStaticMethod() {\n" +
                "        System.out.println(\"This static method is not used\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = analyzer.analyzeFile(testFile.toString());
        
        assertEquals(2, result.size());
        
        // 验证未使用的私有方法
        UnusedElement unusedMethod = result.stream()
            .filter(e -> "unusedPrivateMethod".equals(e.getElementName()))
            .findFirst()
            .orElse(null);
        
        assertNotNull(unusedMethod);
        assertEquals(UnusedElement.ElementType.METHOD, unusedMethod.getType());
        assertEquals("私有方法未被调用", unusedMethod.getReason());
        assertTrue(unusedMethod.isPrivate());
        
        // 验证未使用的静态私有方法
        UnusedElement unusedStaticMethod = result.stream()
            .filter(e -> "unusedStaticMethod".equals(e.getElementName()))
            .findFirst()
            .orElse(null);
        
        assertNotNull(unusedStaticMethod);
        assertTrue(unusedStaticMethod.isStatic());
    }
    
    @Test
    void testSkipSpecialMethods() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public TestClass() {\n" +
                "        // Constructor should be skipped\n" +
                "    }\n" +
                "    \n" +
                "    public static void main(String[] args) {\n" +
                "        // Main method should be skipped\n" +
                "    }\n" +
                "    \n" +
                "    @Override\n" +
                "    public String toString() {\n" +
                "        return \"TestClass\";\n" +
                "    }\n" +
                "    \n" +
                "    @Override\n" +
                "    public boolean equals(Object obj) {\n" +
                "        return super.equals(obj);\n" +
                "    }\n" +
                "    \n" +
                "    @Override\n" +
                "    public int hashCode() {\n" +
                "        return super.hashCode();\n" +
                "    }\n" +
                "    \n" +
                "    private void actualUnusedMethod() {\n" +
                "        System.out.println(\"This should be detected\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = analyzer.analyzeFile(testFile.toString());
        
        // 只有actualUnusedMethod应该被检测为未使用
        assertEquals(1, result.size());
        assertEquals("actualUnusedMethod", result.get(0).getElementName());
    }
    
    @Test
    void testMethodWithParameters() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void publicMethod() {\n" +
                "        usedMethodWithParams(\"test\", 123);\n" +
                "    }\n" +
                "    \n" +
                "    private void usedMethodWithParams(String str, int num) {\n" +
                "        System.out.println(str + num);\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedMethodWithParams(String str, int num, boolean flag) {\n" +
                "        System.out.println(\"Unused method\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = analyzer.analyzeFile(testFile.toString());
        
        assertEquals(1, result.size());
        assertEquals("unusedMethodWithParams", result.get(0).getElementName());
    }
    
    @Test
    void testRecursiveMethodCall() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void publicMethod() {\n" +
                "        recursiveMethod(5);\n" +
                "    }\n" +
                "    \n" +
                "    private void recursiveMethod(int n) {\n" +
                "        if (n > 0) {\n" +
                "            recursiveMethod(n - 1);\n" +
                "        }\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedMethod() {\n" +
                "        System.out.println(\"Not used\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = analyzer.analyzeFile(testFile.toString());
        
        assertEquals(1, result.size());
        assertEquals("unusedMethod", result.get(0).getElementName());
    }
    
    @Test
    void testEmptyFile() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class EmptyClass {\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("EmptyClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = analyzer.analyzeFile(testFile.toString());
        
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testAnalyzeMultipleFiles() throws IOException {
        // 创建第一个文件
        String javaCode1 = "package com.test;\n" +
                "\n" +
                "public class TestClass1 {\n" +
                "    private void unusedMethod1() {\n" +
                "        System.out.println(\"Unused in file 1\");\n" +
                "    }\n" +
                "}\n";
        
        // 创建第二个文件
        String javaCode2 = "package com.test;\n" +
                "\n" +
                "public class TestClass2 {\n" +
                "    private void unusedMethod2() {\n" +
                "        System.out.println(\"Unused in file 2\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile1 = tempDir.resolve("TestClass1.java");
        Path testFile2 = tempDir.resolve("TestClass2.java");
        writeStringToFile(testFile1, javaCode1);
        writeStringToFile(testFile2, javaCode2);
        
        List<String> filePaths = java.util.Arrays.asList(testFile1.toString(), testFile2.toString());
        List<UnusedElement> result = analyzer.analyzeFiles(filePaths);
        
        assertEquals(2, result.size());
        
        // 验证两个文件的未使用方法都被检测到
        assertTrue(result.stream().anyMatch(e -> "unusedMethod1".equals(e.getElementName())));
        assertTrue(result.stream().anyMatch(e -> "unusedMethod2".equals(e.getElementName())));
    }
    
    @Test
    void testInvalidFile() {
        String invalidFilePath = "non-existent-file.java";
        
        // 应该抛出JavaParseException
        assertThrows(JavaParseException.class, () -> {
            analyzer.analyzeFile(invalidFilePath);
        });
    }
}
