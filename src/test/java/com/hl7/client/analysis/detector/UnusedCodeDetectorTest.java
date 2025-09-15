package com.hl7.client.analysis.detector;

import com.hl7.client.analysis.model.UnusedElement;
import com.hl7.client.analysis.model.UsageAnalysisResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 未使用代码检测器测试
 */
class UnusedCodeDetectorTest {
    
    private UnusedCodeDetector detector;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        detector = new UnusedCodeDetector();
    }
    
    private void writeStringToFile(Path path, String content) throws IOException {
        try (FileWriter writer = new FileWriter(path.toFile())) {
            writer.write(content);
        }
    }
    
    @Test
    void testAnalyzeSingleFile() throws IOException {
        // 创建测试Java文件，包含未使用的私有方法、未使用的导入和死代码
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.ArrayList;\n" +
                "import java.util.HashMap; // 未使用的导入\n" +
                "import java.util.Set;     // 未使用的导入\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void publicMethod() {\n" +
                "        List<String> list = new ArrayList<>();\n" +
                "        usedPrivateMethod();\n" +
                "        \n" +
                "        if (true) {\n" +
                "            return; // 后面的代码不可达\n" +
                "            System.out.println(\"Dead code\");\n" +
                "        }\n" +
                "    }\n" +
                "    \n" +
                "    private void usedPrivateMethod() {\n" +
                "        System.out.println(\"This method is used\");\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedPrivateMethod() { // 未使用的私有方法\n" +
                "        System.out.println(\"This method is not used\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        UsageAnalysisResult result = detector.analyzeFile(testFile.toString());
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotalFilesAnalyzed());
        assertTrue(result.getAnalysisTimeMs() > 0);
        
        // 验证未使用的私有方法
        assertNotNull(result.getUnusedMethods());
        assertEquals(1, result.getUnusedMethods().size());
        assertEquals("unusedPrivateMethod", result.getUnusedMethods().get(0).getElementName());
        
        // 验证未使用的导入
        assertNotNull(result.getUnusedImports());
        assertEquals(2, result.getUnusedImports().size());
        assertTrue(result.getUnusedImports().stream()
            .anyMatch(e -> e.getElementName().contains("HashMap")));
        assertTrue(result.getUnusedImports().stream()
            .anyMatch(e -> e.getElementName().contains("Set")));
        
        // 验证死代码
        assertNotNull(result.getDeadCode());
        assertTrue(result.getDeadCode().size() > 0);
        assertTrue(result.getDeadCode().stream()
            .anyMatch(e -> e.getReason().contains("return语句后的代码不可达")));
    }
    
    @Test
    void testAnalyzeMultipleFiles() throws IOException {
        // 创建第一个测试文件
        String javaCode1 = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.Set; // 未使用的导入\n" +
                "\n" +
                "public class TestClass1 {\n" +
                "    \n" +
                "    public void method1() {\n" +
                "        List<String> list = null;\n" +
                "        return;\n" +
                "        System.out.println(\"Dead code\"); // 不可达代码\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedMethod1() { // 未使用的私有方法\n" +
                "        System.out.println(\"Unused\");\n" +
                "    }\n" +
                "}\n";
        
        // 创建第二个测试文件
        String javaCode2 = "package com.test;\n" +
                "\n" +
                "import java.util.Map;\n" +
                "import java.util.HashMap;\n" +
                "import java.io.File; // 未使用的导入\n" +
                "\n" +
                "public class TestClass2 {\n" +
                "    \n" +
                "    public void method2() {\n" +
                "        Map<String, String> map = new HashMap<>();\n" +
                "        \n" +
                "        if (false) {\n" +
                "            System.out.println(\"Dead code\"); // 不可达代码\n" +
                "        }\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedMethod2() { // 未使用的私有方法\n" +
                "        System.out.println(\"Unused\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile1 = tempDir.resolve("TestClass1.java");
        Path testFile2 = tempDir.resolve("TestClass2.java");
        writeStringToFile(testFile1, javaCode1);
        writeStringToFile(testFile2, javaCode2);
        
        List<String> filePaths = Arrays.asList(testFile1.toString(), testFile2.toString());
        UsageAnalysisResult result = detector.analyzeFiles(filePaths);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getTotalFilesAnalyzed());
        assertTrue(result.getAnalysisTimeMs() > 0);
        
        // 验证未使用的私有方法
        assertNotNull(result.getUnusedMethods());
        assertTrue(result.getUnusedMethods().size() > 0);
        
        // 验证未使用的导入
        assertNotNull(result.getUnusedImports());
        assertEquals(2, result.getUnusedImports().size());
        
        // 验证死代码
        assertNotNull(result.getDeadCode());
        assertTrue(result.getDeadCode().size() >= 2);
        
        // 验证总的未使用元素数量
        assertTrue(result.getTotalUnusedElements() >= 6);
    }
    
    @Test
    void testGenerateStatistics() throws IOException {
        // 创建测试Java文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.ArrayList;\n" +
                "import java.util.HashMap; // 未使用的导入\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void publicMethod() {\n" +
                "        List<String> list = new ArrayList<>();\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedPrivateMethod() { // 未使用的私有方法\n" +
                "        System.out.println(\"This method is not used\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        UsageAnalysisResult result = detector.analyzeFile(testFile.toString());
        String statistics = detector.generateStatistics(result);
        
        // 验证统计信息
        assertNotNull(statistics);
        assertTrue(statistics.contains("未使用代码分析统计信息"));
        assertTrue(statistics.contains("分析文件数: 1"));
        assertTrue(statistics.contains("未使用私有方法: 1"));
        assertTrue(statistics.contains("未使用导入语句: 1"));
    }
    
    @Test
    void testGenerateDetailedReport() throws IOException {
        // 创建测试Java文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "import java.util.List;\n" +
                "import java.util.ArrayList;\n" +
                "import java.util.HashMap; // 未使用的导入\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void publicMethod() {\n" +
                "        List<String> list = new ArrayList<>();\n" +
                "        if (true) {\n" +
                "            return;\n" +
                "            System.out.println(\"Dead code\"); // 不可达代码\n" +
                "        }\n" +
                "    }\n" +
                "    \n" +
                "    private void unusedPrivateMethod() { // 未使用的私有方法\n" +
                "        System.out.println(\"This method is not used\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        UsageAnalysisResult result = detector.analyzeFile(testFile.toString());
        String report = detector.generateDetailedReport(result);
        
        // 验证报告内容
        assertNotNull(report);
        assertTrue(report.contains("未使用代码详细报告"));
        assertTrue(report.contains("未使用的私有方法"));
        assertTrue(report.contains("未使用的导入语句"));
        assertTrue(report.contains("死代码和不可达代码"));
        assertTrue(report.contains("unusedPrivateMethod"));
        assertTrue(report.contains("HashMap"));
    }
    
    @Test
    void testEmptyFile() throws IOException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class EmptyClass {\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("EmptyClass.java");
        writeStringToFile(testFile, javaCode);
        
        UsageAnalysisResult result = detector.analyzeFile(testFile.toString());
        
        // 空类不应该有未使用的元素
        assertNotNull(result);
        assertEquals(0, result.getTotalUnusedElements());
    }
    
    @Test
    void testNonExistentFile() {
        String nonExistentFile = tempDir.resolve("NonExistent.java").toString();
        
        UsageAnalysisResult result = detector.analyzeFile(nonExistentFile);
        
        // 不存在的文件应该返回空结果
        assertNotNull(result);
        assertEquals(0, result.getTotalUnusedElements());
    }
}