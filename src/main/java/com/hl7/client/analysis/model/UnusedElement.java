package com.hl7.client.analysis.model;

/**
 * 未使用的代码元素
 */
public class UnusedElement {
    
    public enum ElementType {
        METHOD,
        FIELD,
        CLASS,
        IMPORT,
        VARIABLE
    }
    
    private String filePath;
    private String elementName;
    private ElementType type;
    private int lineNumber;
    private String reason;
    private String className;
    private String signature;
    private boolean isPrivate;
    private boolean isStatic;
    
    public UnusedElement() {}
    
    public UnusedElement(String filePath, String elementName, ElementType type, 
                        int lineNumber, String reason) {
        this.filePath = filePath;
        this.elementName = elementName;
        this.type = type;
        this.lineNumber = lineNumber;
        this.reason = reason;
    }
    
    // Getters and setters
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public String getElementName() { return elementName; }
    public void setElementName(String elementName) { this.elementName = elementName; }
    
    public ElementType getType() { return type; }
    public void setType(ElementType type) { this.type = type; }
    
    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
    
    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }
    
    public boolean isStatic() { return isStatic; }
    public void setStatic(boolean isStatic) { this.isStatic = isStatic; }
    
    @Override
    public String toString() {
        return "UnusedElement{" +
                "filePath='" + filePath + '\'' +
                ", elementName='" + elementName + '\'' +
                ", type=" + type +
                ", lineNumber=" + lineNumber +
                ", reason='" + reason + '\'' +
                ", className='" + className + '\'' +
                '}';
    }
}