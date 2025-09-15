package com.hl7.client.analysis.core;

import com.hl7.client.analysis.model.ProjectInfo;
import com.hl7.client.analysis.model.SourceFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

/**
 * 项目扫描器
 * 负责扫描项目结构，识别源文件、配置文件等
 */
@Component
public class ProjectScanner {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectScanner.class);
    
    /**
     * 扫描项目，获取项目信息
     * @param projectPath 项目根路径
     * @return 项目信息
     */
    public ProjectInfo scanProject(Path projectPath) throws IOException {
        logger.info("扫描项目结构: {}", projectPath);
        
        ProjectInfo.Builder builder = ProjectInfo.builder()
                .projectPath(projectPath)
                .projectName(projectPath.getFileName().toString());
        
        // 扫描Java源文件
        List<SourceFile> javaFiles = scanJavaFiles(projectPath);
        builder.javaFiles(javaFiles);
        
        // 扫描配置文件
        List<Path> configFiles = scanConfigFiles(projectPath);
        builder.configFiles(configFiles);
        
        // 扫描资源文件
        List<Path> resourceFiles = scanResourceFiles(projectPath);
        builder.resourceFiles(resourceFiles);
        
        // 查找Maven配置
        Path pomFile = projectPath.resolve("pom.xml");
        if (Files.exists(pomFile)) {
            builder.pomFile(pomFile);
        }
        
        ProjectInfo projectInfo = builder.build();
        logger.info("项目扫描完成: {} 个Java文件, {} 个配置文件, {} 个资源文件", 
                   javaFiles.size(), configFiles.size(), resourceFiles.size());
        
        return projectInfo;
    }
    
    /**
     * 扫描Java源文件
     */
    private List<SourceFile> scanJavaFiles(Path projectPath) throws IOException {
        List<SourceFile> javaFiles = new ArrayList<>();
        Path srcPath = projectPath.resolve("src/main/java");
        
        if (!Files.exists(srcPath)) {
            logger.warn("源代码目录不存在: {}", srcPath);
            return javaFiles;
        }
        
        Files.walkFileTree(srcPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) {
                    SourceFile sourceFile = SourceFile.builder()
                            .filePath(file)
                            .relativePath(projectPath.relativize(file))
                            .size(attrs.size())
                            .lastModified(attrs.lastModifiedTime().toMillis())
                            .build();
                    javaFiles.add(sourceFile);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        
        return javaFiles;
    }
    
    /**
     * 扫描配置文件
     */
    private List<Path> scanConfigFiles(Path projectPath) throws IOException {
        List<Path> configFiles = new ArrayList<>();
        Path resourcePath = projectPath.resolve("src/main/resources");
        
        if (!Files.exists(resourcePath)) {
            return configFiles;
        }
        
        Files.walkFileTree(resourcePath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.getFileName().toString();
                if (fileName.endsWith(".properties") || 
                    fileName.endsWith(".yml") || 
                    fileName.endsWith(".yaml") ||
                    fileName.endsWith(".xml")) {
                    configFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        
        return configFiles;
    }
    
    /**
     * 扫描资源文件
     */
    private List<Path> scanResourceFiles(Path projectPath) throws IOException {
        List<Path> resourceFiles = new ArrayList<>();
        Path resourcePath = projectPath.resolve("src/main/resources");
        
        if (!Files.exists(resourcePath)) {
            return resourceFiles;
        }
        
        Files.walkFileTree(resourcePath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.getFileName().toString();
                // 排除配置文件，只包含其他资源文件
                if (!fileName.endsWith(".properties") && 
                    !fileName.endsWith(".yml") && 
                    !fileName.endsWith(".yaml") &&
                    !fileName.endsWith(".xml")) {
                    resourceFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        
        return resourceFiles;
    }
}