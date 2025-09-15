package com.hl7.client.analysis.model;

import java.util.List;
import java.util.Set;

/**
 * 解析的字段信息
 */
public class ParsedField {
    private String name;
    private String type;
    private Set<String> modifiers;
    private int lineNumber;
    private String className;
    private boolean isPrivate;
    private boolean isStatic;
    private boolean isFinal;
    private String initialValue;
    private List<String> annotations;

    public ParsedField() {}

    public ParsedField(String name, String type, Set<String> modifiers, 
                      int lineNumber, String className) {
        this.name = name;
        this.type = type;
        this.modifiers = modifiers;
        this.lineNumber = lineNumber;
        this.className = className;
        this.isPrivate = modifiers.contains("private");
        this.isStatic = modifiers.contains("static");
        this.isFinal = modifiers.contains("final");
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Set<String> getModifiers() { return modifiers; }
    public void setModifiers(Set<String> modifiers) { 
        this.modifiers = modifiers;
        this.isPrivate = modifiers.contains("private");
        this.isStatic = modifiers.contains("static");
        this.isFinal = modifiers.contains("final");
    }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }

    public boolean isStatic() { return isStatic; }
    public void setStatic(boolean isStatic) { this.isStatic = isStatic; }

    public boolean isFinal() { return isFinal; }
    public void setFinal(boolean isFinal) { this.isFinal = isFinal; }

    public String getInitialValue() { return initialValue; }
    public void setInitialValue(String initialValue) { this.initialValue = initialValue; }

    public List<String> getAnnotations() { return annotations; }
    public void setAnnotations(List<String> annotations) { this.annotations = annotations; }

    @Override
    public String toString() {
        return "ParsedField{" +
                "name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", className='" + className + '\'' +
                ", lineNumber=" + lineNumber +
                ", isPrivate=" + isPrivate +
                '}';
    }
}