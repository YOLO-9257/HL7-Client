package com.hl7.client.analysis.parser;

import com.hl7.client.analysis.model.ParsedClass;
import com.hl7.client.analysis.model.ParsedImport;

import java.util.List;

/**
 * Java源代码解析结果
 */
public class JavaParseResult {
    private String filePath;
    private String packageName;
    private List<ParsedImport> imports;
    private List<ParsedClass> classes;
    private boolean parseSuccessful;
    private String errorMessage;

    public JavaParseResult(String filePath) {
        this.filePath = filePath;
        this.parseSuccessful = true;
    }

    // Getters and setters
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public List<ParsedImport> getImports() { return imports; }
    public void setImports(List<ParsedImport> imports) { this.imports = imports; }

    public List<ParsedClass> getClasses() { return classes; }
    public void setClasses(List<ParsedClass> classes) { this.classes = classes; }

    public boolean isParseSuccessful() { return parseSuccessful; }
    public void setParseSuccessful(boolean parseSuccessful) { this.parseSuccessful = parseSuccessful; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    /**
     * 获取解析统计信息
     */
    public ParseStatistics getStatistics() {
        ParseStatistics stats = new ParseStatistics();
        stats.setFilePath(filePath);
        stats.setImportCount(imports != null ? imports.size() : 0);
        stats.setClassCount(classes != null ? classes.size() : 0);
        
        if (classes != null) {
            int totalMethods = classes.stream()
                .mapToInt(clazz -> clazz.getMethods() != null ? clazz.getMethods().size() : 0)
                .sum();
            int totalFields = classes.stream()
                .mapToInt(clazz -> clazz.getFields() != null ? clazz.getFields().size() : 0)
                .sum();
            
            stats.setMethodCount(totalMethods);
            stats.setFieldCount(totalFields);
        }
        
        return stats;
    }

    @Override
    public String toString() {
        return "JavaParseResult{" +
                "filePath='" + filePath + '\'' +
                ", packageName='" + packageName + '\'' +
                ", classCount=" + (classes != null ? classes.size() : 0) +
                ", importCount=" + (imports != null ? imports.size() : 0) +
                ", parseSuccessful=" + parseSuccessful +
                '}';
    }

    /**
     * 解析统计信息
     */
    public static class ParseStatistics {
        private String filePath;
        private int importCount;
        private int classCount;
        private int methodCount;
        private int fieldCount;

        // Getters and setters
        public String getFilePath() { return filePath; }
        public void setFilePath(String filePath) { this.filePath = filePath; }

        public int getImportCount() { return importCount; }
        public void setImportCount(int importCount) { this.importCount = importCount; }

        public int getClassCount() { return classCount; }
        public void setClassCount(int classCount) { this.classCount = classCount; }

        public int getMethodCount() { return methodCount; }
        public void setMethodCount(int methodCount) { this.methodCount = methodCount; }

        public int getFieldCount() { return fieldCount; }
        public void setFieldCount(int fieldCount) { this.fieldCount = fieldCount; }

        @Override
        public String toString() {
            return "ParseStatistics{" +
                    "filePath='" + filePath + '\'' +
                    ", importCount=" + importCount +
                    ", classCount=" + classCount +
                    ", methodCount=" + methodCount +
                    ", fieldCount=" + fieldCount +
                    '}';
        }
    }
}