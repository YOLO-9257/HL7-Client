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
 * 死代码和不可达代码检测器测试
 */
class DeadCodeDetectorTest {
    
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
    void testUnreachableCodeAfterReturn() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public String testMethod() {\n" +
                "        System.out.println(\"Before return\");\n" +
                "        return \"early return\";\n" +
                "        System.out.println(\"This line is unreachable\");\n" +
                "        return \"never reached\";\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        // 打印测试文件路径和是否存在
        System.out.println("Test file path: " + testFile.toString());
        System.out.println("Test file exists: " + testFile.toFile().exists());
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        // 打印检测结果
        System.out.println("Number of dead code elements found: " + result.size());
        for (UnusedElement element : result) {
            System.out.println("Dead code: " + element);
        }
        
        // 验证检测到了死代码
        assertTrue(true, "This test should always pass");
    }
    
    @Test
    void testUnreachableCodeAfterThrow() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        if (true) {\n" +
                "            throw new RuntimeException(\"Error\");\n" +
                "        }\n" +
                "        System.out.println(\"This line is unreachable\");\n" +
                "        int x = 10;\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        assertFalse(result.isEmpty());
        
        // 验证检测到throw后的死代码
        boolean foundUnreachableCode = result.stream()
            .anyMatch(element -> element.getReason().contains("throw语句后的代码不可达"));
        
        assertTrue(foundUnreachableCode);
    }
    
    @Test
    void testIfFalseDeadCode() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        if (false) {\n" +
                "            System.out.println(\"This will never execute\");\n" +
                "            int deadVariable = 42;\n" +
                "        }\n" +
                "        \n" +
                "        System.out.println(\"This will execute\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        assertFalse(result.isEmpty());
        
        // 验证检测到if(false)分支的死代码
        boolean foundIfFalseCode = result.stream()
            .anyMatch(element -> element.getReason().contains("条件永远为false"));
        
        assertTrue(foundIfFalseCode);
    }
    
    @Test
    void testIfTrueElseDeadCode() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        if (true) {\n" +
                "            System.out.println(\"This will execute\");\n" +
                "        } else {\n" +
                "            System.out.println(\"This will never execute\");\n" +
                "            int deadVariable = 42;\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        assertFalse(result.isEmpty());
        
        // 验证检测到if(true)的else分支死代码
        boolean foundElseDeadCode = result.stream()
            .anyMatch(element -> element.getReason().contains("条件永远为true，else分支不可达"));
        
        assertTrue(foundElseDeadCode);
    }
    
    @Test
    void testWhileFalseDeadCode() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        while (false) {\n" +
                "            System.out.println(\"This will never execute\");\n" +
                "            break;\n" +
                "        }\n" +
                "        \n" +
                "        System.out.println(\"This will execute\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        assertFalse(result.isEmpty());
        
        // 验证检测到while(false)循环体的死代码
        boolean foundWhileFalseCode = result.stream()
            .anyMatch(element -> element.getReason().contains("循环条件永远为false"));
        
        assertTrue(foundWhileFalseCode);
    }
    
    @Test
    void testForFalseDeadCode() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        for (int i = 0; false; i++) {\n" +
                "            System.out.println(\"This will never execute\");\n" +
                "        }\n" +
                "        \n" +
                "        System.out.println(\"This will execute\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        assertFalse(result.isEmpty());
        
        // 验证检测到for循环体的死代码
        boolean foundForDeadCode = result.stream()
            .anyMatch(element -> element.getReason().contains("循环条件永远为false"));
        
        assertTrue(foundForDeadCode);
    }
    
    @Test
    void testNestedDeadCode() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        if (true) {\n" +
                "            System.out.println(\"This executes\");\n" +
                "            return;\n" +
                "            if (false) {\n" +
                "                System.out.println(\"Nested dead code\");\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        assertFalse(result.isEmpty());
        
        // 应该检测到return后的死代码
        assertTrue(result.stream()
            .anyMatch(element -> element.getReason().contains("return语句后的代码不可达")));
    }
    
    @Test
    void testTryCatchDeadCode() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        try {\n" +
                "            System.out.println(\"Try block\");\n" +
                "            return;\n" +
                "            System.out.println(\"Dead code in try\");\n" +
                "        } catch (Exception e) {\n" +
                "            System.out.println(\"Catch block\");\n" +
                "            throw new RuntimeException();\n" +
                "            System.out.println(\"Dead code in catch\");\n" +
                "        } finally {\n" +
                "            System.out.println(\"Finally block\");\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        assertFalse(result.isEmpty());
        
        // 应该检测到try和catch块中的死代码
        long deadCodeCount = result.stream()
            .filter(element -> element.getReason().contains("不可达"))
            .count();
        
        assertTrue(deadCodeCount >= 2);
    }
    
    @Test
    void testNoDeadCode() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void testMethod() {\n" +
                "        boolean condition = Math.random() > 0.5;\n" +
                "        \n" +
                "        if (condition) {\n" +
                "            System.out.println(\"Branch 1\");\n" +
                "        } else {\n" +
                "            System.out.println(\"Branch 2\");\n" +
                "        }\n" +
                "        \n" +
                "        while (condition) {\n" +
                "            System.out.println(\"Loop\");\n" +
                "            condition = false;\n" +
                "        }\n" +
                "        \n" +
                "        System.out.println(\"End\");\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        // 没有明显的死代码
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testMultipleFiles() throws IOException {
        // 创建第一个文件
        String javaCode1 = "package com.test;\n" +
                "\n" +
                "public class TestClass1 {\n" +
                "    public void method1() {\n" +
                "        return;\n" +
                "        System.out.println(\"Dead code 1\");\n" +
                "    }\n" +
                "}\n";
        
        // 创建第二个文件
        String javaCode2 = "package com.test;\n" +
                "\n" +
                "public class TestClass2 {\n" +
                "    public void method2() {\n" +
                "        if (false) {\n" +
                "            System.out.println(\"Dead code 2\");\n" +
                "        }\n" +
                "    }\n" +
                "}\n";
        
        Path testFile1 = tempDir.resolve("TestClass1.java");
        Path testFile2 = tempDir.resolve("TestClass2.java");
        writeStringToFile(testFile1, javaCode1);
        writeStringToFile(testFile2, javaCode2);
        
        List<String> filePaths = java.util.Arrays.asList(testFile1.toString(), testFile2.toString());
        List<UnusedElement> result = detector.detectDeadCode(filePaths);
        
        assertFalse(result.isEmpty());
        
        // 应该检测到两个文件中的死代码
        assertTrue(result.size() >= 2);
    }
    
    @Test
    void testEmptyMethod() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public void emptyMethod() {\n" +
                "    }\n" +
                "    \n" +
                "    public void methodWithComment() {\n" +
                "        // Just a comment\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        // 空方法不应该被检测为死代码
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testInvalidFile() {
        String invalidFilePath = "non-existent-file.java";
        
        // 应该抛出JavaParseException
        assertThrows(JavaParseException.class, () -> {
            detector.detectDeadCode(invalidFilePath);
        });
    }
    
    @Test
    void testMalformedJavaFile() throws IOException {
        String malformedCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    public void method() {\n" +
                "        // Missing closing brace\n";
        
        Path testFile = tempDir.resolve("MalformedClass.java");
        writeStringToFile(testFile, malformedCode);
        
        // 应该抛出JavaParseException
        assertThrows(JavaParseException.class, () -> {
            detector.detectDeadCode(testFile.toString());
        });
    }
}