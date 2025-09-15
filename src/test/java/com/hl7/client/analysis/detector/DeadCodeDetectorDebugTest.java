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

/**
 * Debug test for DeadCodeDetector
 */
class DeadCodeDetectorDebugTest {
    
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
    void debugDeadCodeDetection() throws IOException, JavaParseException {
        String javaCode = "package com.test;\n" +
                "\n" +
                "public class TestClass {\n" +
                "    \n" +
                "    public String testMethod() {\n" +
                "        if (true) {\n" +
                "            return \"early return\";\n" +
                "        }\n" +
                "        System.out.println(\"This line is unreachable\");\n" +
                "        return \"never reached\";\n" +
                "    }\n" +
                "}\n";
        
        Path testFile = tempDir.resolve("TestClass.java");
        writeStringToFile(testFile, javaCode);
        
        System.out.println("Test file path: " + testFile.toString());
        System.out.println("Test file exists: " + testFile.toFile().exists());
        
        List<UnusedElement> result = detector.detectDeadCode(testFile.toString());
        
        System.out.println("Number of dead code elements found: " + result.size());
        for (UnusedElement element : result) {
            System.out.println("Dead code: " + element.toString());
        }
    }
}