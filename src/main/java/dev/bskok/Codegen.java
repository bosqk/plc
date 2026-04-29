package dev.bskok;

import dev.bskok.antlr.PjpLangBaseVisitor;
import dev.bskok.antlr.PjpLangParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Codegen extends PjpLangBaseVisitor<LangType> {
    private final Map<String, LangType> variableTypes;
    private final List<Instruction> instructions = new ArrayList<>();
    private int labelCounter = 0;

    public Codegen(Map<String, LangType> variableTypes) {
        this.variableTypes = variableTypes;
    }

    public List<Instruction> generate(PjpLangParser.ProgramContext program) {
        instructions.clear();
        labelCounter = 0;
        visit(program);
        return List.copyOf(instructions);
    }

    private int newLabel() {
        return labelCounter++;
    }

    private void emit(Instruction instruction) {
        instructions.add(instruction);
    }

    private String typeCode(LangType type) {
        return switch (type) {
            case INT -> "I";
            case FLOAT -> "F";
            case BOOL -> "B";
            case STRING -> "S";
            default -> throw new IllegalArgumentException("Unsupported type for codegen: " + type);
        };
    }

    @Override
    public LangType visitProgram(PjpLangParser.ProgramContext ctx) {
        ctx.statement().forEach(this::visit);
        return LangType.ERROR;
    }

    @Override
    public LangType visitEmptyStatement(PjpLangParser.EmptyStatementContext ctx) {
        return LangType.ERROR;
    }

    @Override
    public LangType visitDeclarationStatement(PjpLangParser.DeclarationStatementContext ctx) {
        LangType declaredType = parseDeclaredType(ctx.type().getText());
        for (var idToken : ctx.idList().ID()) {
            emitDefaultInit(idToken.getText(), declaredType);
        }
        return LangType.ERROR;
    }

    @Override
    public LangType visitReadStatement(PjpLangParser.ReadStatementContext ctx) {
        for (var idToken : ctx.idList().ID()) {
            String id = idToken.getText();
            emit(Instruction.typed("read", typeCode(variableTypes.get(id))));
            emit(Instruction.withValue("save", id));
        }
        return LangType.ERROR;
    }

    @Override
    public LangType visitWriteStatement(PjpLangParser.WriteStatementContext ctx) {
        int count = 0;
        for (PjpLangParser.ExpressionContext expression : ctx.expressionList().expression()) {
            visit(expression);
            count++;
        }
        emit(Instruction.withValue("print", count));
        return LangType.ERROR;
    }

    @Override
    public LangType visitFileOpenStatement(PjpLangParser.FileOpenStatementContext ctx) {
        String id = ctx.ID().getText();
        String filename = ctx.STRING().getText();

        emit(Instruction.full("push", "S", Instruction.unquote(filename)));
        emit(Instruction.op("fopen"));
        emit(Instruction.withValue("save", id));
        return LangType.ERROR;
    }

    @Override
    public LangType visitFileAppendStatement(PjpLangParser.FileAppendStatementContext ctx) {
        String id = ctx.ID().getText();
        emit(Instruction.withValue("load", id));
        ctx.expressionList().expression().forEach(this::visit);
        emit(Instruction.withValue("fappend", ctx.expressionList().expression().size() + 1));
        return LangType.ERROR;
    }

    @Override
    public LangType visitExpressionStatment(PjpLangParser.ExpressionStatmentContext ctx) {
        visit(ctx.expression());
        emit(Instruction.op("pop"));
        return LangType.ERROR;
    }

    @Override
    public LangType visitBlockStatement(PjpLangParser.BlockStatementContext ctx) {
        ctx.statement().forEach(this::visit);
        return LangType.ERROR;
    }

    @Override
    public LangType visitIfStatement(PjpLangParser.IfStatementContext ctx) {
        int elseLabel = newLabel();
        int endLabel = newLabel();

        visit(ctx.expression());
        emit(Instruction.withValue("fjmp", elseLabel));
        visit(ctx.statement(0));

        if (ctx.statement().size() > 1) {
            emit(Instruction.withValue("jmp", endLabel));
            emit(Instruction.withValue("label", elseLabel));
            visit(ctx.statement(1));
            emit(Instruction.withValue("label", endLabel));
        } else {
            emit(Instruction.withValue("label", elseLabel));
        }

        return LangType.ERROR;
    }

    @Override
    public LangType visitWhileStatement(PjpLangParser.WhileStatementContext ctx) {
        int startLabel = newLabel();
        int endLabel = newLabel();

        emit(Instruction.withValue("label", startLabel));
        visit(ctx.expression());
        emit(Instruction.withValue("fjmp", endLabel));
        visit(ctx.statement());
        emit(Instruction.withValue("jmp", startLabel));
        emit(Instruction.withValue("label", endLabel));

        return LangType.ERROR;
    }

    @Override
    public LangType visitAssignment(PjpLangParser.AssignmentContext ctx) {
        String id = ctx.ID().getText();
        LangType target = variableTypes.get(id);
        LangType source = visit(ctx.expression());

        if (target == LangType.FLOAT && source == LangType.INT) {
            emit(Instruction.op("itof"));
        }

        emit(Instruction.withValue("save", id));
        // Assignment is an expression, so leave assigned value on stack.
        emit(Instruction.withValue("load", id));
        return target;
    }

    @Override
    public LangType visitLogicalOr(PjpLangParser.LogicalOrContext ctx) {
        visit(ctx.expression(0));
        visit(ctx.expression(1));
        emit(Instruction.op("or"));
        return LangType.BOOL;
    }

    @Override
    public LangType visitLogicalAnd(PjpLangParser.LogicalAndContext ctx) {
        visit(ctx.expression(0));
        visit(ctx.expression(1));
        emit(Instruction.op("and"));
        return LangType.BOOL;
    }

    @Override
    public LangType visitLogicalNot(PjpLangParser.LogicalNotContext ctx) {
        visit(ctx.expression());
        emit(Instruction.op("not"));
        return LangType.BOOL;
    }

    @Override
    public LangType visitUnaryminus(PjpLangParser.UnaryminusContext ctx) {
        LangType type = visit(ctx.expression());
        emit(Instruction.typed("uminus", typeCode(type)));
        return type;
    }

    @Override
    public LangType visitBinaryOp(PjpLangParser.BinaryOpContext ctx) {
        String op = ctx.getChild(1).getText();

        if (".".equals(op)) {
            visit(ctx.expression(0));
            visit(ctx.expression(1));
            emit(Instruction.op("concat"));
            return LangType.STRING;
        }

        LangType leftType = inferExpressionType(ctx.expression(0));
        LangType rightType = inferExpressionType(ctx.expression(1));
        LangType evalType = (leftType == LangType.FLOAT || rightType == LangType.FLOAT) ? LangType.FLOAT : LangType.INT;

        visitWithNumericCoercion(ctx.expression(0), evalType);
        visitWithNumericCoercion(ctx.expression(1), evalType);

        emit(Instruction.typed("+".equals(op) ? "add" : "sub", typeCode(evalType)));
        return evalType;
    }

    @Override
    public LangType visitMulDivOp(PjpLangParser.MulDivOpContext ctx) {
        String op = ctx.getChild(1).getText();

        if ("%".equals(op)) {
            visit(ctx.expression(0));
            visit(ctx.expression(1));
            emit(Instruction.op("mod"));
            return LangType.INT;
        }

        LangType leftType = inferExpressionType(ctx.expression(0));
        LangType rightType = inferExpressionType(ctx.expression(1));
        LangType evalType = (leftType == LangType.FLOAT || rightType == LangType.FLOAT) ? LangType.FLOAT : LangType.INT;

        visitWithNumericCoercion(ctx.expression(0), evalType);
        visitWithNumericCoercion(ctx.expression(1), evalType);

        emit(Instruction.typed("/".equals(op) ? "div" : "mul", typeCode(evalType)));
        return evalType;
    }

    @Override
    public LangType visitRelationship(PjpLangParser.RelationshipContext ctx) {
        String op = ctx.getChild(1).getText();
        LangType leftType = inferExpressionType(ctx.expression(0));
        LangType rightType = inferExpressionType(ctx.expression(1));
        LangType evalType = (leftType == LangType.FLOAT || rightType == LangType.FLOAT) ? LangType.FLOAT : LangType.INT;

        visitWithNumericCoercion(ctx.expression(0), evalType);
        visitWithNumericCoercion(ctx.expression(1), evalType);

        emit(Instruction.typed(">".equals(op) ? "gt" : "lt", typeCode(evalType)));
        return LangType.BOOL;
    }

    @Override
    public LangType visitComparison(PjpLangParser.ComparisonContext ctx) {
        LangType leftType = inferExpressionType(ctx.expression(0));
        LangType rightType = inferExpressionType(ctx.expression(1));

        LangType evalType;
        if (leftType == LangType.STRING && rightType == LangType.STRING) {
            visit(ctx.expression(0));
            visit(ctx.expression(1));
            evalType = LangType.STRING;
        } else {
            evalType = (leftType == LangType.FLOAT || rightType == LangType.FLOAT) ? LangType.FLOAT : LangType.INT;
            visitWithNumericCoercion(ctx.expression(0), evalType);
            visitWithNumericCoercion(ctx.expression(1), evalType);
        }

        String op = ctx.getChild(1).getText();
        emit(Instruction.typed("eq", typeCode(evalType)));
        if ("!=".equals(op)) {
            emit(Instruction.op("not"));
        }

        return LangType.BOOL;
    }

    @Override
    public LangType visitParentheses(PjpLangParser.ParenthesesContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public LangType visitLiteralExpr(PjpLangParser.LiteralExprContext ctx) {
        return visit(ctx.literal());
    }

    @Override
    public LangType visitVariableExpr(PjpLangParser.VariableExprContext ctx) {
        String id = ctx.ID().getText();
        emit(Instruction.withValue("load", id));
        return variableTypes.get(id);
    }

    @Override
    public LangType visitLiteral(PjpLangParser.LiteralContext ctx) {
        if (ctx.INT() != null) {
            emit(Instruction.full("push", "I", Integer.parseInt(ctx.INT().getText())));
            return LangType.INT;
        }
        if (ctx.FLOAT() != null) {
            emit(Instruction.full("push", "F", Double.parseDouble(ctx.FLOAT().getText())));
            return LangType.FLOAT;
        }
        if (ctx.BOOL() != null) {
            emit(Instruction.full("push", "B", Boolean.parseBoolean(ctx.BOOL().getText())));
            return LangType.BOOL;
        }

        emit(Instruction.full("push", "S", Instruction.unquote(ctx.STRING().getText())));
        return LangType.STRING;
    }

    private void visitWithNumericCoercion(PjpLangParser.ExpressionContext ctx, LangType targetNumericType) {
        LangType actual = visit(ctx);
        if (targetNumericType == LangType.FLOAT && actual == LangType.INT) {
            emit(Instruction.op("itof"));
        }
    }

    private LangType inferExpressionType(PjpLangParser.ExpressionContext ctx) {
        if (ctx instanceof PjpLangParser.AssignmentContext a) {
            return variableTypes.get(a.ID().getText());
        }
        if (ctx instanceof PjpLangParser.LogicalOrContext || ctx instanceof PjpLangParser.LogicalAndContext
            || ctx instanceof PjpLangParser.LogicalNotContext || ctx instanceof PjpLangParser.RelationshipContext
            || ctx instanceof PjpLangParser.ComparisonContext) {
            return LangType.BOOL;
        }
        if (ctx instanceof PjpLangParser.VariableExprContext v) {
            return variableTypes.get(v.ID().getText());
        }
        if (ctx instanceof PjpLangParser.ParenthesesContext p) {
            return inferExpressionType(p.expression());
        }
        if (ctx instanceof PjpLangParser.UnaryminusContext u) {
            return inferExpressionType(u.expression());
        }
        if (ctx instanceof PjpLangParser.BinaryOpContext b) {
            if (".".equals(b.getChild(1).getText())) {
                return LangType.STRING;
            }
            LangType l = inferExpressionType(b.expression(0));
            LangType r = inferExpressionType(b.expression(1));
            return (l == LangType.FLOAT || r == LangType.FLOAT) ? LangType.FLOAT : LangType.INT;
        }
        if (ctx instanceof PjpLangParser.MulDivOpContext m) {
            if ("%".equals(m.getChild(1).getText())) {
                return LangType.INT;
            }
            LangType l = inferExpressionType(m.expression(0));
            LangType r = inferExpressionType(m.expression(1));
            return (l == LangType.FLOAT || r == LangType.FLOAT) ? LangType.FLOAT : LangType.INT;
        }
        if (ctx instanceof PjpLangParser.LiteralExprContext lit) {
            if (lit.literal().INT() != null) {
                return LangType.INT;
            }
            if (lit.literal().FLOAT() != null) {
                return LangType.FLOAT;
            }
            if (lit.literal().BOOL() != null) {
                return LangType.BOOL;
            }
            return LangType.STRING;
        }
        return LangType.ERROR;
    }

    private LangType parseDeclaredType(String text) {
        return switch (text) {
            case "int" -> LangType.INT;
            case "float" -> LangType.FLOAT;
            case "bool" -> LangType.BOOL;
            case "string" -> LangType.STRING;
            case "File" -> LangType.FILE;
            default -> LangType.ERROR;
        };
    }

    private void emitDefaultInit(String id, LangType type) {
        switch (type) {
            case INT -> emit(Instruction.full("push", "I", 0));
            case FLOAT -> emit(Instruction.full("push", "F", 0.0));
            case BOOL -> emit(Instruction.full("push", "B", false));
            case STRING -> emit(Instruction.full("push", "S", ""));
            default -> {
                return;
            }
        }
        emit(Instruction.withValue("save", id));
    }
}
