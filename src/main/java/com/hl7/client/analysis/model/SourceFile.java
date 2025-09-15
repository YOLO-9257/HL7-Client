package com.hl7.client.analysis.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 源文件信息
 * 包含源文件的基本信息和统计数据
 */
public class SourceFile {
    
    private final Path filePath;
    private final Path relativePath;
    private final long size;
    private final long lastModified;
    private Long lineCount;
    
    private SourceFile(Builder builder) {
        this.filePath = builder.filePath;
        this.relativePath = builder.relativePath;
        this.size = builder.size;
        this.lastModified = builder.lastModified;
    }
    
    public Path getFilePath() {
        return filePath;
    }
    
    public Path getRelativePath() {
        return relativePath;
    }
    
    public long getSize() {
        return size;
    }
    
    public long getLastModified() {
        return lastModified;
    }
    
    public String getFileName() {
        return filePath.getFileName().toString();
    }
    
    public String getPackageName() {
        String relativePath = this.relativePath.toString().replace('\\', '/');
        if (relativePath.startsWith("src/main/java/")) {
            String packagePath = relativePath.substring("src/main/java/".length());
            int lastSlash = packagePath.lastIndexOf('/');
            if (lastSlash > 0) {
                packagePath = packagePath.substring(0, lastSlash);
                return packagePath.replace('/', '.');
            }
        }
        return "";
    }
    
    public long getLineCount() {
        if (lineCount == null) {
            try {
                lineCount = Files.lines(filePath).count();
            } catch (IOException e) {
                lineCount = 0L;
            }
        }
        return lineCount;
    }
    
    public String readContent() throws IOException {
        return new String(Files.readAllBytes(filePath));
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * 源文件构建器
     */
    public static class Builder {
        private Path filePath;
        private Path relativePath;
        private long size;
        private long lastModified;
        
        public Builder filePath(Path filePath) {
            this.filePath = filePath;
            return this;
        }
        
        public Builder relativePath(Path relativePath) {
            this.relativePath = relativePath;
            return this;
        }
        
        public Builder size(long size) {
            this.size = size;
            return this;
        }
        
        public Builder lastModified(long lastModified) {
            this.lastModified = lastModified;
            return this;
        }
        
        public SourceFile build() {
            if (filePath == null) {
                throw new IllegalStateException("File path is required");
            }
            return new SourceFile(this);
        }
    }
}