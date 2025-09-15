package com.hl7.client.analysis.model;

import java.util.List;
import java.util.Set;

/**
 * 解析的类信息
 */
public class ParsedClass {
    private String name;
    private String packageName;
    private String fullyQualifiedName;
    private Set<String> modifiers;
    private int lineNumber;
    private String superClass;
    private List<String> interfaces;
    private List<ParsedMethod> methods;
    private List<ParsedField> fields;
    private List<String> imports;
    private List<String> annotations;
    private boolean isInterface;
    private boolean isEnum;
    private boolean isAbstract;

    public ParsedClass() {}

    public ParsedClass(String name, String packageName, Set<String> modifiers, int lineNumber) {
        this.name = name;
        this.packageName = packageName;
        this.fullyQualifiedName = packageName != null ? packageName + "." + name : name;
        this.modifiers = modifiers;
        this.lineNumber = lineNumber;
        this.isInterface = modifiers.contains("interface");
        this.isEnum = modifiers.contains("enum");
        this.isAbstract = modifiers.contains("abstract");
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getFullyQualifiedName() { return fullyQualifiedName; }
    public void setFullyQualifiedName(String fullyQualifiedName) { this.fullyQualifiedName = fullyQualifiedName; }

    public Set<String> getModifiers() { return modifiers; }
    public void setModifiers(Set<String> modifiers) { 
        this.modifiers = modifiers;
        this.isInterface = modifiers.contains("interface");
        this.isEnum = modifiers.contains("enum");
        this.isAbstract = modifiers.contains("abstract");
    }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getSuperClass() { return superClass; }
    public void setSuperClass(String superClass) { this.superClass = superClass; }

    public List<String> getInterfaces() { return interfaces; }
    public void setInterfaces(List<String> interfaces) { this.interfaces = interfaces; }

    public List<ParsedMethod> getMethods() { return methods; }
    public void setMethods(List<ParsedMethod> methods) { this.methods = methods; }

    public List<ParsedField> getFields() { return fields; }
    public void setFields(List<ParsedField> fields) { this.fields = fields; }

    public List<String> getImports() { return imports; }
    public void setImports(List<String> imports) { this.imports = imports; }

    public List<String> getAnnotations() { return annotations; }
    public void setAnnotations(List<String> annotations) { this.annotations = annotations; }

    public boolean isInterface() { return isInterface; }
    public void setInterface(boolean isInterface) { this.isInterface = isInterface; }

    public boolean isEnum() { return isEnum; }
    public void setEnum(boolean isEnum) { this.isEnum = isEnum; }

    public boolean isAbstract() { return isAbstract; }
    public void setAbstract(boolean isAbstract) { this.isAbstract = isAbstract; }

    @Override
    public String toString() {
        return "ParsedClass{" +
                "name='" + name + '\'' +
                ", packageName='" + packageName + '\'' +
                ", fullyQualifiedName='" + fullyQualifiedName + '\'' +
                ", lineNumber=" + lineNumber +
                ", methodCount=" + (methods != null ? methods.size() : 0) +
                ", fieldCount=" + (fields != null ? fields.size() : 0) +
                '}';
    }
}