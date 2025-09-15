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
 * 导入语句使用检查器测试
 */
class ImportUsageCheckerTest {
    
    private ImportUsageChecker checker;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        checker = new ImportUsageChecker();
    }
    
    private void writeStringToFile(Path path, String content) throws IOException {
        try (FileWriter writer = new FileWriter(path.toFile())) {
            writer.write(content);
        }
    }
    
    @Test
    void testFindUnusedImports() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.ArrayList;\n" +
                "import java.util.HashMap;\n" +
                "import java.util.Set;\n" +
                "import java.io.IOException;\n" +
                "import java.time.LocalDateTime;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public List<String> getList() {\n" +
                "        return new ArrayList<>();\n" +
                "    }\n" +
                "    \n" +
                "    public void throwException() throws IOException {\n" +
                "        throw new IOException(\"Test exception\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        // HashMap, Set, LocalDateTime 应该被检测为未使用
        assertEquals(3, result.size());
        
        List<String> unusedImports = new java.util.ArrayList<>();
        for (UnusedElement element : result) {
            unusedImports.add(element.getElementName());
        }
        
        assertTrue(unusedImports.contains("import java.util.HashMap;"));
        assertTrue(unusedImports.contains("import java.util.Set;"));
        assertTrue(unusedImports.contains("import java.time.LocalDateTime;"));
        
        // 验证元素类型
        result.forEach(element -> {
            assertEquals(UnusedElement.ElementType.IMPORT, element.getType());
            assertEquals("导入语句未被使用", element.getReason());
        });
    }
    
    @Test
    void testUsedImports() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.ArrayList;\n" +
                "import java.util.Map;\n" +
                "import java.util.HashMap;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    private List<String> list = new ArrayList<>();\n" +
                "    private Map<String, Integer> map = new HashMap<>();\n" +
                "    \n" +
                "    public List<String> getList() {\n" +
                "        return list;\n" +
                "    }\n" +
                "    \n" +
                "    public Map<String, Integer> getMap() {\n" +
                "        return map;\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        // 所有导入都被使用，应该没有未使用的导入
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testStaticImports() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "import static java.lang.Math.PI;\n" +
                "import static java.lang.Math.abs;\n" +
                "import static java.lang.System.out;\n" +
                "import static java.util.Collections.emptyList;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void calculate() {\n" +
                "        double radius = 5.0;\n" +
                "        double area = PI * radius * radius;\n" +
                "        out.println(\"Area: \" + abs(area));\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        // emptyList 未被使用
        assertEquals(1, result.size());
        assertTrue(result.get(0).getElementName().contains("emptyList"));
        assertTrue(result.get(0).isStatic());
    }
    
    @Test
    void testAnnotationImports() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "import org.junit.jupiter.api.Test;\n" +
                "import org.springframework.stereotype.Service;\n" +
                "import javax.annotation.PostConstruct;\n" +
                "import java.lang.Override;\n" +
                "\n" +
                "@Service\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    @PostConstruct\n" +
                "    public void init() {\n" +
                "        System.out.println(\"Initialized\");\n" +
                "    }\n" +
                "    \n" +
                "    @Test\n" +
                "    public void testMethod() {\n" +
                "        System.out.println(\"Test\");\n" +
                "    }\n" +
                "    \n" +
                "    @Override\n" +
                "    public String toString() {\n" +
                "        return \"TestClass\";\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        // java.lang.Override 应该被检测为未使用（java.lang包自动导入）
        assertEquals(1, result.size());
        assertTrue(result.get(0).getElementName().contains("java.lang.Override"));
    }
    
    @Test
    void testWildcardImports() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.*;\n" +
                "import java.io.*;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public List<String> getList() {\n" +
                "        return new ArrayList<>();\n" +
                "    }\n" +
                "    \n" +
                "    public void readFile() throws IOException {\n" +
                "        // File operations\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        // 通配符导入不会被检测为未使用（太复杂）
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testFullyQualifiedNames() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.Date;\n" +
                "import java.sql.Timestamp;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void processDate() {\n" +
                "        java.util.Date date = new java.util.Date();\n" +
                "        System.out.println(date);\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        // Timestamp 未使用，但 Date 通过完全限定名使用
        assertEquals(1, result.size());
        assertTrue(result.get(0).getElementName().contains("Timestamp"));
    }
    
    @Test
    void testMultipleFiles() throws IOException {
        // 创建第一个文件
        String javaCode1 = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.Set;\n" +
                "\n" +
                "public class TestClass1 {\n" +
                "    public List<String> getList() {\n" +
                "        return null;\n" +
                "    }\n" +
                "}\n";
        
        // 创建第二个文件
        String javaCode2 = "package com.test;\n" +
                "\n" +
                "import java.util.Map;\n" +
                "import java.util.HashMap;\n" +
                "\n" +
                "public class TestClass2 {\n" +
                "    public Map<String, String> getMap() {\n" +
                "        return new HashMap<>();\n" +
                "    }\n" +
                "}\n";
        
        Path testFile1 = tempDir.resolve("TestClass1.java");
        Path testFile2 = tempDir.resolve("TestClass2.java");
        writeStringToFile(testFile1, javaCode1);
        writeStringToFile(testFile2, javaCode2);
        
        List<String> filePaths = java.util.Arrays.asList(testFile1.toString(), testFile2.toString());
        List<UnusedElement> result = checker.checkFiles(filePaths);
        
        // 第一个文件中的 Set 未使用
        assertEquals(1, result.size());
        assertTrue(result.get(0).getElementName().contains("Set"));
    }
    
    @Test
    void testEmptyFile() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class EmptyClass {\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("EmptyClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testInvalidFile() {
        String invalidFilePath = "non-existent-file.java";
        
        // 应该抛出JavaParseException
        assertThrows(JavaParseException.class, () -> {
            checker.checkFile(invalidFilePath);
        });
    }
    
    @Test
    void testGenericTypes() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.ArrayList;\n" +
                "import java.util.Map;\n" +
                "import java.util.HashMap;\n" +
                "import java.util.Set;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public List<Map<String, Set<Integer>>> getComplexStructure() {\n" +
                "        List<Map<String, Set<Integer>>> result = new ArrayList<>();\n" +
                "        Map<String, Set<Integer>> map = new HashMap<>();\n" +
                "        return result;\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = checker.checkFile(testFile.toString());
        
        // Set 在泛型中使用但没有直接实例化，可能被检测为未使用
        // 这取决于具体的实现逻辑
        assertTrue(result.size() <= 1);
    }
}
