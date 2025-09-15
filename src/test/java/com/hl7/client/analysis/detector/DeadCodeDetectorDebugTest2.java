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
 * 死代码检测器调试测试
 * 用于验证死代码检测器的功能
 */
public class DeadCodeDetectorDebugTest2 {

    private DeadCodeDetector detector;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        detector = new DeadCodeDetector();
    }
    
    private void writeStringToFile(Path path, String content) throws IOException {
        try (FileWriter writer = new FileWriter(path.toFile())) {
            writer.write(content);
        }
    }
    
    @Test
    void testDetectReturnDeadCode() throws IOException, JavaParseException {
        // 创建包含return语句后死代码的测试文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        System.out.println(\"Before return\");\n" +
                "        return;\n" +
                "        System.out.println(\"After return - dead code\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 打印测试文件路径和是否存在
        System.out.println("Test file path: " + testFile.toString());
        System.out.println("Test file exists: " + testFile.toFile().exists());
        
        // 执行死代码检测
        List<UnusedElement> deadCode = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + deadCode.size());
        for (UnusedElement element : deadCode) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测结果
        assertFalse(deadCode.isEmpty(), "应该检测到死代码");
        assertTrue(deadCode.stream()
            .anyMatch(e -> e.getReason().contains("return语句后的代码不可达")),
            "应该检测到return语句后的不可达代码");
    }
    
    @Test
    void testDetectIfTrueElseDeadCode() throws IOException, JavaParseException {
        // 创建包含if(true)的else分支死代码的测试文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        if (true) {\n" +
                "            System.out.println(\"Always executed\");\n" +
                "        } else {\n" +
                "            System.out.println(\"Never executed - dead code\");\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 执行死代码检测
        List<UnusedElement> deadCode = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + deadCode.size());
        for (UnusedElement element : deadCode) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测结果
        assertFalse(deadCode.isEmpty(), "应该检测到死代码");
        assertTrue(deadCode.stream()
            .anyMatch(e -> e.getReason().contains("条件永远为true，else分支不可达")),
            "应该检测到if(true)的else分支不可达代码");
    }
    
    @Test
    void testDetectIfFalseDeadCode() throws IOException, JavaParseException {
        // 创建包含if(false)的分支死代码的测试文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        if (false) {\n" +
                "            System.out.println(\"Never executed - dead code\");\n" +
                "        } else {\n" +
                "            System.out.println(\"Always executed\");\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 执行死代码检测
        List<UnusedElement> deadCode = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + deadCode.size());
        for (UnusedElement element : deadCode) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测结果
        assertFalse(deadCode.isEmpty(), "应该检测到死代码");
        assertTrue(deadCode.stream()
            .anyMatch(e -> e.getReason().contains("条件永远为false")),
            "应该检测到if(false)分支不可达代码");
    }
    
    @Test
    void testDetectWhileFalseDeadCode() throws IOException, JavaParseException {
        // 创建包含while(false)的循环体死代码的测试文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        while (false) {\n" +
                "            System.out.println(\"Never executed - dead code\");\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 执行死代码检测
        List<UnusedElement> deadCode = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + deadCode.size());
        for (UnusedElement element : deadCode) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测结果
        assertFalse(deadCode.isEmpty(), "应该检测到死代码");
        assertTrue(deadCode.stream()
            .anyMatch(e -> e.getReason().contains("循环条件永远为false")),
            "应该检测到while(false)循环体不可达代码");
    }
    
    @Test
    void testDetectForFalseDeadCode() throws IOException, JavaParseException {
        // 创建包含for循环条件为false的循环体死代码的测试文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        for (int i = 0; false; i++) {\n" +
                "            System.out.println(\"Never executed - dead code\");\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 执行死代码检测
        List<UnusedElement> deadCode = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + deadCode.size());
        for (UnusedElement element : deadCode) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测结果
        assertFalse(deadCode.isEmpty(), "应该检测到死代码");
        assertTrue(deadCode.stream()
            .anyMatch(e -> e.getReason().contains("循环条件永远为false")),
            "应该检测到for循环条件为false的循环体不可达代码");
    }
    
    @Test
    void testDetectThrowDeadCode() throws IOException, JavaParseException {
        // 创建包含throw语句后死代码的测试文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        System.out.println(\"Before throw\");\n" +
                "        throw new RuntimeException(\"Test exception\");\n" +
                "        System.out.println(\"After throw - dead code\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 执行死代码检测
        List<UnusedElement> deadCode = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + deadCode.size());
        for (UnusedElement element : deadCode) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测结果
        assertFalse(deadCode.isEmpty(), "应该检测到死代码");
        assertTrue(deadCode.stream()
            .anyMatch(e -> e.getReason().contains("throw语句后的代码不可达")),
            "应该检测到throw语句后的不可达代码");
    }
    
    @Test
    void testDetectComplexDeadCode() throws IOException, JavaParseException {
        // 创建包含多种死代码情况的复杂测试文件
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod1() {\n" +
                "        return;\n" +
                "        System.out.println(\"Dead code after return\");\n" +
                "    }\n" +
                "    \n" +
                "    public void testMethod2() {\n" +
                "        if (true) {\n" +
                "            System.out.println(\"Always executed\");\n" +
                "        } else {\n" +
                "            System.out.println(\"Dead code in else branch\");\n" +
                "        }\n" +
                "    }\n" +
                "    \n" +
                "    public void testMethod3() {\n" +
                "        if (false) {\n" +
                "            System.out.println(\"Dead code in if branch\");\n" +
                "        }\n" +
                "    }\n" +
                "    \n" +
                "    public void testMethod4() {\n" +
                "        while (false) {\n" +
                "            System.out.println(\"Dead code in while loop\");\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 执行死代码检测
        List<UnusedElement> deadCode = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + deadCode.size());
        for (UnusedElement element : deadCode) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测结果
        assertTrue(deadCode.size() >= 4, "应该检测到至少4个死代码块");
        
        // 验证各种类型的死代码都被检测到
        assertTrue(deadCode.stream().anyMatch(e -> e.getReason().contains("return语句后的代码不可达")), 
            "应该检测到return语句后的不可达代码");
        assertTrue(deadCode.stream().anyMatch(e -> e.getReason().contains("条件永远为true，else分支不可达")), 
            "应该检测到if(true)的else分支不可达代码");
        assertTrue(deadCode.stream().anyMatch(e -> e.getReason().contains("条件永远为false")), 
            "应该检测到if(false)分支不可达代码");
        assertTrue(deadCode.stream().anyMatch(e -> e.getReason().contains("循环条件永远为false")), 
            "应该检测到while(false)循环体不可达代码");
    }
}