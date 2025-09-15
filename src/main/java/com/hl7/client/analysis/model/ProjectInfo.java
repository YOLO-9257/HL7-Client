package com.hl7.client.analysis.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 项目信息
 * 包含项目的基本信息和文件结构
 */
public class ProjectInfo {
    
    private final Path projectPath;
    private final String projectName;
    private final List<SourceFile> javaFiles;
    private final List<Path> configFiles;
    private final List<Path> resourceFiles;
    private final Path pomFile;
    
    private ProjectInfo(Builder builder) {
        this.projectPath = builder.projectPath;
        this.projectName = builder.projectName;
        this.javaFiles = new ArrayList<>(builder.javaFiles);
        this.configFiles = new ArrayList<>(builder.configFiles);
        this.resourceFiles = new ArrayList<>(builder.resourceFiles);
        this.pomFile = builder.pomFile;
    }
    
    public Path getProjectPath() {
        return projectPath;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public List<SourceFile> getJavaFiles() {
        return new ArrayList<>(javaFiles);
    }
    
    public List<Path> getConfigFiles() {
        return new ArrayList<>(configFiles);
    }
    
    public List<Path> getResourceFiles() {
        return new ArrayList<>(resourceFiles);
    }
    
    public Path getPomFile() {
        return pomFile;
    }
    
    public boolean hasPomFile() {
        return pomFile != null;
    }
    
    public int getTotalJavaFiles() {
        return javaFiles.size();
    }
    
    public long getTotalLinesOfCode() {
        return javaFiles.stream()
                .mapToLong(SourceFile::getLineCount)
                .sum();
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * 项目信息构建器
     */
    public static class Builder {
        private Path projectPath;
        private String projectName;
        private List<SourceFile> javaFiles = new ArrayList<>();
        private List<Path> configFiles = new ArrayList<>();
        private List<Path> resourceFiles = new ArrayList<>();
        private Path pomFile;
        
        public Builder projectPath(Path projectPath) {
            this.projectPath = projectPath;
            return this;
        }
        
        public Builder projectName(String projectName) {
            this.projectName = projectName;
            return this;
        }
        
        public Builder javaFiles(List<SourceFile> javaFiles) {
            this.javaFiles = new ArrayList<>(javaFiles);
            return this;
        }
        
        public Builder configFiles(List<Path> configFiles) {
            this.configFiles = new ArrayList<>(configFiles);
            return this;
        }
        
        public Builder resourceFiles(List<Path> resourceFiles) {
            this.resourceFiles = new ArrayList<>(resourceFiles);
            return this;
        }
        
        public Builder pomFile(Path pomFile) {
            this.pomFile = pomFile;
            return this;
        }
        
        public ProjectInfo build() {
            if (projectPath == null) {
                throw new IllegalStateException("Project path is required");
            }
            if (projectName == null || projectName.trim().isEmpty()) {
                throw new IllegalStateException("Project name is required");
            }
            return new ProjectInfo(this);
        }
    }
}