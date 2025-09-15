package com.hl7.client.analysis.core;

import com.hl7.client.analysis.model.ProjectInfo;
import com.hl7.client.analysis.model.SourceFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 项目扫描器测试
 */
class ProjectScannerTest {
    
    @TempDir
    Path tempDir;
    
    @Test
    void testScanProject() throws IOException {
        // 创建测试项目结构
        Path projectRoot = tempDir.resolve("test-project");
        Path srcDir = projectRoot.resolve("src/main/java/com/example");
        Path resourceDir = projectRoot.resolve("src/main/resources");
        Files.createDirectories(srcDir);
        Files.createDirectories(resourceDir);
        
        // 创建测试文件
        Files.write(srcDir.resolve("TestClass.java"), 
                   "public class TestClass { }".getBytes());
        Files.write(resourceDir.resolve("application.properties"), 
                   "server.port=8080".getBytes());
        Files.write(projectRoot.resolve("pom.xml"), 
                   "<project></project>".getBytes());
        
        // 执行扫描
        ProjectScanner scanner = new ProjectScanner();
        ProjectInfo projectInfo = scanner.scanProject(projectRoot);
        
        // 验证结果
        assertNotNull(projectInfo);
        assertEquals("test-project", projectInfo.getProjectName());
        assertEquals(projectRoot, projectInfo.getProjectPath());
        assertTrue(projectInfo.hasPomFile());
        
        // 验证Java文件
        assertEquals(1, projectInfo.getJavaFiles().size());
        SourceFile javaFile = projectInfo.getJavaFiles().get(0);
        assertEquals("TestClass.java", javaFile.getFileName());
        assertEquals("com.example", javaFile.getPackageName());
        
        // 验证配置文件
        assertEquals(1, projectInfo.getConfigFiles().size());
        assertTrue(projectInfo.getConfigFiles().get(0).toString().endsWith("application.properties"));
    }
    
    @Test
    void testScanEmptyProject() throws IOException {
        // 创建空项目
        Path projectRoot = tempDir.resolve("empty-project");
        Files.createDirectories(projectRoot);
        
        // 执行扫描
        ProjectScanner scanner = new ProjectScanner();
        ProjectInfo projectInfo = scanner.scanProject(projectRoot);
        
        // 验证结果
        assertNotNull(projectInfo);
        assertEquals("empty-project", projectInfo.getProjectName());
        assertEquals(0, projectInfo.getJavaFiles().size());
        assertEquals(0, projectInfo.getConfigFiles().size());
        assertFalse(projectInfo.hasPomFile());
    }
}