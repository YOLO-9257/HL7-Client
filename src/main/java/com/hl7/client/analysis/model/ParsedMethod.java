package com.hl7.client.analysis.model;

import java.util.List;
import java.util.Set;

/**
 * 解析的方法信息
 */
public class ParsedMethod {
    private String name;
    private String returnType;
    private List<String> parameters;
    private Set<String> modifiers;
    private int lineNumber;
    private String signature;
    private boolean isPrivate;
    private boolean isStatic;
    private String className;
    private List<String> annotations;

    public ParsedMethod() {}

    public ParsedMethod(String name, String returnType, List<String> parameters, 
                       Set<String> modifiers, int lineNumber, String className) {
        this.name = name;
        this.returnType = returnType;
        this.parameters = parameters;
        this.modifiers = modifiers;
        this.lineNumber = lineNumber;
        this.className = className;
        this.isPrivate = modifiers.contains("private");
        this.isStatic = modifiers.contains("static");
        this.signature = generateSignature();
    }

    private String generateSignature() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append("(");
        if (parameters != null) {
            sb.append(String.join(", ", parameters));
        }
        sb.append(")");
        return sb.toString();
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getReturnType() { return returnType; }
    public void setReturnType(String returnType) { this.returnType = returnType; }

    public List<String> getParameters() { return parameters; }
    public void setParameters(List<String> parameters) { this.parameters = parameters; }

    public Set<String> getModifiers() { return modifiers; }
    public void setModifiers(Set<String> modifiers) { 
        this.modifiers = modifiers;
        this.isPrivate = modifiers.contains("private");
        this.isStatic = modifiers.contains("static");
    }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }

    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }

    public boolean isStatic() { return isStatic; }
    public void setStatic(boolean isStatic) { this.isStatic = isStatic; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public List<String> getAnnotations() { return annotations; }
    public void setAnnotations(List<String> annotations) { this.annotations = annotations; }

    @Override
    public String toString() {
        return "ParsedMethod{" +
                "name='" + name + '\'' +
                ", returnType='" + returnType + '\'' +
                ", signature='" + signature + '\'' +
                ", className='" + className + '\'' +
                ", lineNumber=" + lineNumber +
                ", isPrivate=" + isPrivate +
                '}';
    }
}