package com.hl7.client.analysis.model;

/**
 * 解析的导入语句信息
 */
public class ParsedImport {
    private String importStatement;
    private String packageName;
    private String className;
    private boolean isStatic;
    private boolean isWildcard;
    private int lineNumber;

    public ParsedImport() {}

    public ParsedImport(String importStatement, int lineNumber) {
        this.importStatement = importStatement;
        this.lineNumber = lineNumber;
        parseImportStatement();
    }

    private void parseImportStatement() {
        if (importStatement == null) return;
        
        String cleanImport = importStatement.trim();
        if (cleanImport.startsWith("import ")) {
            cleanImport = cleanImport.substring(7).trim();
        }
        if (cleanImport.endsWith(";")) {
            cleanImport = cleanImport.substring(0, cleanImport.length() - 1);
        }

        this.isStatic = cleanImport.startsWith("static ");
        if (isStatic) {
            cleanImport = cleanImport.substring(7).trim();
        }

        this.isWildcard = cleanImport.endsWith(".*");
        if (isWildcard) {
            this.packageName = cleanImport.substring(0, cleanImport.length() - 2);
            this.className = "*";
        } else {
            int lastDot = cleanImport.lastIndexOf('.');
            if (lastDot > 0) {
                this.packageName = cleanImport.substring(0, lastDot);
                this.className = cleanImport.substring(lastDot + 1);
            } else {
                this.className = cleanImport;
            }
        }
    }

    // Getters and setters
    public String getImportStatement() { return importStatement; }
    public void setImportStatement(String importStatement) { 
        this.importStatement = importStatement;
        parseImportStatement();
    }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public boolean isStatic() { return isStatic; }
    public void setStatic(boolean isStatic) { this.isStatic = isStatic; }

    public boolean isWildcard() { return isWildcard; }
    public void setWildcard(boolean isWildcard) { this.isWildcard = isWildcard; }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getFullyQualifiedName() {
        if (packageName != null && className != null && !isWildcard) {
            return packageName + "." + className;
        }
        return importStatement;
    }

    @Override
    public String toString() {
        return "ParsedImport{" +
                "importStatement='" + importStatement + '\'' +
                ", packageName='" + packageName + '\'' +
                ", className='" + className + '\'' +
                ", isStatic=" + isStatic +
                ", isWildcard=" + isWildcard +
                ", lineNumber=" + lineNumber +
                '}';
    }
}