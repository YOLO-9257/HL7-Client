package com.hl7.client.analysis.detector;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.*;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.hl7.client.analysis.model.UnusedElement;
import com.hl7.client.analysis.parser.JavaParseException;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

/**
 * 死代码和不可达代码检测器
 * 检测永远不会被执行的代码块
 */
public class DeadCodeDetector {
    
    private final JavaParser javaParser;
    
    public DeadCodeDetector() {
        this.javaParser = new JavaParser();
    }
    
    /**
     * 检测单个文件中的死代码
     * @param filePath 文件路径
     * @return 死代码列表
     * @throws JavaParseException 解析异常
     */
    public List<UnusedElement> detectDeadCode(String filePath) throws JavaParseException {
        List<UnusedElement> deadCodeElements = new ArrayList<>();
        
        try {
            File file = new File(filePath);
            ParseResult<CompilationUnit> parseResult = javaParser.parse(file);
            
            if (!parseResult.isSuccessful()) {
                throw new JavaParseException("Failed to parse file: " + filePath);
            }
            
            CompilationUnit cu = parseResult.getResult().orElse(null);
            if (cu == null) {
                return deadCodeElements;
            }
            
            // 使用访问者模式检测死代码
            DeadCodeVisitor visitor = new DeadCodeVisitor(filePath);
            visitor.visit(cu, deadCodeElements);
            
        } catch (FileNotFoundException e) {
            throw new JavaParseException("File not found: " + filePath, e);
        }
        
        return deadCodeElements;
    }
    
    /**
     * 检测多个文件中的死代码
     * @param filePaths 文件路径列表
     * @return 死代码列表
     */
    public List<UnusedElement> detectDeadCode(List<String> filePaths) {
        List<UnusedElement> allDeadCode = new ArrayList<>();
        
        for (String filePath : filePaths) {
            try {
                List<UnusedElement> deadCode = detectDeadCode(filePath);
                allDeadCode.addAll(deadCode);
            } catch (JavaParseException e) {
                System.err.println("Error detecting dead code in file " + filePath + ": " + e.getMessage());
            }
        }
        
        return allDeadCode;
    }
    
    /**
     * 死代码检测访问者
     */
    private static class DeadCodeVisitor extends VoidVisitorAdapter<List<UnusedElement>> {
        
        private final String filePath;
        
        public DeadCodeVisitor(String filePath) {
            this.filePath = filePath;
        }
        
        @Override
        public void visit(MethodDeclaration method, List<UnusedElement> deadCodeElements) {
            super.visit(method, deadCodeElements);
            
            if (method.getBody().isPresent()) {
                BlockStmt body = method.getBody().get();
                analyzeBlock(body, deadCodeElements, method.getNameAsString());
            }
        }
        
        /**
         * 分析代码块中的死代码
         */
        private void analyzeBlock(BlockStmt block, List<UnusedElement> deadCodeElements, String methodName) {
            List<Statement> statements = block.getStatements();
            
            for (int i = 0; i < statements.size(); i++) {
                Statement stmt = statements.get(i);
                
                // 检查return语句后的代码
                if (stmt instanceof ReturnStmt) {
                    checkUnreachableCode(statements, i + 1, deadCodeElements, methodName, "return语句后的代码不可达");
                    break;
                }
                
                // 检查throw语句后的代码
                if (stmt instanceof ThrowStmt) {
                    checkUnreachableCode(statements, i + 1, deadCodeElements, methodName, "throw语句后的代码不可达");
                    break;
                }
                
                // 检查if语句中的死代码
                if (stmt instanceof IfStmt) {
                    boolean ifAlwaysReturns = analyzeIfStatement((IfStmt) stmt, deadCodeElements, methodName);
                    if (ifAlwaysReturns) {
                        // 如果if语句总是返回，那么后续代码不可达
                        checkUnreachableCode(statements, i + 1, deadCodeElements, methodName, "throw语句后的代码不可达");
                        break;
                    }
                }
                
                // 检查while循环中的死代码
                if (stmt instanceof WhileStmt) {
                    analyzeWhileStatement((WhileStmt) stmt, deadCodeElements, methodName);
                }
                
                // 检查for循环中的死代码
                if (stmt instanceof ForStmt) {
                    analyzeForStatement((ForStmt) stmt, deadCodeElements, methodName);
                }
                
                // 检查try-catch语句中的死代码
                if (stmt instanceof TryStmt) {
                    analyzeTryStatement((TryStmt) stmt, deadCodeElements, methodName);
                }
                
                // 递归检查嵌套的代码块
                if (stmt instanceof BlockStmt) {
                    analyzeBlock((BlockStmt) stmt, deadCodeElements, methodName);
                }
            }
        }
        
        /**
         * 检查不可达代码
         */
        private void checkUnreachableCode(List<Statement> statements, int startIndex, 
                                        List<UnusedElement> deadCodeElements, String methodName, String reason) {
            for (int i = startIndex; i < statements.size(); i++) {
                Statement stmt = statements.get(i);
                
                // 跳过空语句和注释
                if (stmt.isEmptyStmt() || stmt.toString().trim().isEmpty()) {
                    continue;
                }
                
                int lineNumber = stmt.getBegin().map(pos -> pos.line).orElse(0);
                
                UnusedElement deadCode = new UnusedElement(
                    filePath,
                    "不可达代码",
                    UnusedElement.ElementType.METHOD,
                    lineNumber,
                    reason
                );
                deadCode.setClassName(methodName);
                deadCodeElements.add(deadCode);
            }
        }
        
        /**
         * 分析if语句中的死代码
         * @return true if the if statement always returns (making subsequent code unreachable)
         */
        private boolean analyzeIfStatement(IfStmt ifStmt, List<UnusedElement> deadCodeElements, String methodName) {
            // 检查条件是否为常量
            String condition = ifStmt.getCondition().toString();
            boolean alwaysReturns = false;
            
            if ("true".equals(condition) || "false".equals(condition)) {
                int lineNumber = ifStmt.getBegin().map(pos -> pos.line).orElse(0);
                
                if ("false".equals(condition)) {
                    // if(false)的then分支是死代码
                    UnusedElement deadCode = new UnusedElement(
                        filePath,
                        "if(false)分支",
                        UnusedElement.ElementType.METHOD,
                        lineNumber,
                        "条件永远为false，代码不可达"
                    );
                    deadCode.setClassName(methodName);
                    deadCodeElements.add(deadCode);
                } else {
                    // if(true)的else分支是死代码
                    if (ifStmt.getElseStmt().isPresent()) {
                        UnusedElement deadCode = new UnusedElement(
                            filePath,
                            "if(true)的else分支",
                            UnusedElement.ElementType.METHOD,
                            lineNumber,
                            "条件永远为true，else分支不可达"
                        );
                        deadCode.setClassName(methodName);
                        deadCodeElements.add(deadCode);
                    }
                    
                    // 检查if(true)分支是否包含return或throw语句
                    if (blockAlwaysReturns(ifStmt.getThenStmt()) || blockAlwaysThrows(ifStmt.getThenStmt())) {
                        alwaysReturns = true;
                    }
                }
            } else {
                // 对于非常量条件，检查分支是否都会返回
                boolean thenReturns = blockAlwaysReturns(ifStmt.getThenStmt()) || blockAlwaysThrows(ifStmt.getThenStmt());
                boolean elseReturns = false;
                
                if (ifStmt.getElseStmt().isPresent()) {
                    elseReturns = blockAlwaysReturns(ifStmt.getElseStmt().get()) || blockAlwaysThrows(ifStmt.getElseStmt().get());
                }
                
                // 如果两个分支都会返回或抛出异常，那么后续代码不可达
                if (thenReturns && elseReturns) {
                    alwaysReturns = true;
                }
            }
            
            // 递归检查if语句的分支
            if (ifStmt.getThenStmt() instanceof BlockStmt) {
                analyzeBlock((BlockStmt) ifStmt.getThenStmt(), deadCodeElements, methodName);
            }
            
            if (ifStmt.getElseStmt().isPresent() && ifStmt.getElseStmt().get() instanceof BlockStmt) {
                analyzeBlock((BlockStmt) ifStmt.getElseStmt().get(), deadCodeElements, methodName);
            }
            
            return alwaysReturns;
        }
        
        /**
         * 检查语句块是否总是返回
         */
        private boolean blockAlwaysReturns(Statement stmt) {
            if (stmt instanceof ReturnStmt) {
                return true;
            }
            
            if (stmt instanceof BlockStmt) {
                BlockStmt block = (BlockStmt) stmt;
                List<Statement> statements = block.getStatements();
                
                for (Statement s : statements) {
                    if (s instanceof ReturnStmt) {
                        return true;
                    }
                    // 可以扩展检查嵌套的if语句等
                }
            }
            
            return false;
        }
        
        /**
         * 检查语句块是否总是抛出异常
         */
        private boolean blockAlwaysThrows(Statement stmt) {
            if (stmt instanceof ThrowStmt) {
                return true;
            }
            
            if (stmt instanceof BlockStmt) {
                BlockStmt block = (BlockStmt) stmt;
                List<Statement> statements = block.getStatements();
                
                for (Statement s : statements) {
                    if (s instanceof ThrowStmt) {
                        return true;
                    }
                    // 可以扩展检查嵌套的if语句等
                }
            }
            
            return false;
        }
        
        /**
         * 分析while循环中的死代码
         */
        private void analyzeWhileStatement(WhileStmt whileStmt, List<UnusedElement> deadCodeElements, String methodName) {
            String condition = whileStmt.getCondition().toString();
            
            if ("false".equals(condition)) {
                int lineNumber = whileStmt.getBegin().map(pos -> pos.line).orElse(0);
                
                UnusedElement deadCode = new UnusedElement(
                    filePath,
                    "while(false)循环体",
                    UnusedElement.ElementType.METHOD,
                    lineNumber,
                    "循环条件永远为false，循环体不可达"
                );
                deadCode.setClassName(methodName);
                deadCodeElements.add(deadCode);
            }
            
            // 递归检查循环体
            if (whileStmt.getBody() instanceof BlockStmt) {
                analyzeBlock((BlockStmt) whileStmt.getBody(), deadCodeElements, methodName);
            }
        }
        
        /**
         * 分析for循环中的死代码
         */
        private void analyzeForStatement(ForStmt forStmt, List<UnusedElement> deadCodeElements, String methodName) {
            if (forStmt.getCompare().isPresent()) {
                String condition = forStmt.getCompare().get().toString();
                
                if ("false".equals(condition)) {
                    int lineNumber = forStmt.getBegin().map(pos -> pos.line).orElse(0);
                    
                    UnusedElement deadCode = new UnusedElement(
                        filePath,
                        "for循环体",
                        UnusedElement.ElementType.METHOD,
                        lineNumber,
                        "循环条件永远为false，循环体不可达"
                    );
                    deadCode.setClassName(methodName);
                    deadCodeElements.add(deadCode);
                }
            }
            
            // 递归检查循环体
            if (forStmt.getBody() instanceof BlockStmt) {
                analyzeBlock((BlockStmt) forStmt.getBody(), deadCodeElements, methodName);
            }
        }
        
        /**
         * 分析try-catch语句中的死代码
         */
        private void analyzeTryStatement(TryStmt tryStmt, List<UnusedElement> deadCodeElements, String methodName) {
            // 检查try块
            analyzeBlock(tryStmt.getTryBlock(), deadCodeElements, methodName);
            
            // 检查catch块
            for (CatchClause catchClause : tryStmt.getCatchClauses()) {
                analyzeBlock(catchClause.getBody(), deadCodeElements, methodName);
            }
            
            // 检查finally块
            if (tryStmt.getFinallyBlock().isPresent()) {
                analyzeBlock(tryStmt.getFinallyBlock().get(), deadCodeElements, methodName);
            }
        }
    }
}