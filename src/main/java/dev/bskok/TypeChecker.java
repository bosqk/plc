package dev.bskok;

import dev.bskok.antlr.PjpLangBaseVisitor;
import dev.bskok.antlr.PjpLangParser;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TypeChecker extends PjpLangBaseVisitor<LangType> {
    private final Map<String, LangType> symbols = new LinkedHashMap<>();
    private final List<String> errors = new ArrayList<>();

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public List<String> getErrors() {
        return errors;
    }

    public Map<String, LangType> getSymbols() {
        return symbols;
    }

    @Override
    public LangType visitProgram(PjpLangParser.ProgramContext ctx) {
        ctx.statement().forEach(this::visit);
        return LangType.ERROR;
    }

    @Override
    public LangType visitDeclarationStatement(PjpLangParser.DeclarationStatementContext ctx) {
        LangType declaredType = parseDeclaredType(ctx.type());
        for (var idToken : ctx.idList().idDecl()) {
            String id = idToken.ID().getText();
            if (symbols.containsKey(id)) {
                report(idToken.ID().getSymbol(), "Variable '" + id + "' is already declared.");
                continue;
            }
            if (idToken.ID() != null && idToken.INT() == null) { // scalar type
                symbols.put(id, declaredType);
            }
            if (idToken.ID() != null && idToken.INT() != null) { // array type
                symbols.put(id, toArrayType(declaredType));
            }
        }

        return LangType.ERROR;
    }

    @Override
    public LangType visitReadStatement(PjpLangParser.ReadStatementContext ctx) {
        for (var idToken : ctx.idList().idDecl()) {
            String id = idToken.ID().getText();
            if (!symbols.containsKey(id)) {
                report(idToken.ID().getSymbol(), "Variable '" + id + "' must be declared before read.");
            }
        }
        return LangType.ERROR;
    }

    @Override
    public LangType visitWriteStatement(PjpLangParser.WriteStatementContext ctx) {
        for (PjpLangParser.ExpressionContext expression : ctx.expressionList().expression()) {
            visit(expression);
        }
        return LangType.ERROR;
    }

    @Override
    public LangType visitExpressionStatment(PjpLangParser.ExpressionStatmentContext ctx) {
        visit(ctx.expression());
        return LangType.ERROR;
    }

    @Override
    public LangType visitBlockStatement(PjpLangParser.BlockStatementContext ctx) {
        ctx.statement().forEach(this::visit);
        return LangType.ERROR;
    }

    @Override
    public LangType visitIfStatement(PjpLangParser.IfStatementContext ctx) {
        LangType conditionType = visit(ctx.expression());
        if (conditionType != LangType.BOOL && conditionType != LangType.ERROR) {
            report(ctx.expression().getStart(), "If condition must be bool, got " + conditionType + ".");
        }

        // statement(0) is the if branch, statement(1) is optional else branch.
        ctx.statement().forEach(this::visit);
        return LangType.ERROR;
    }

    @Override
    public LangType visitWhileStatement(PjpLangParser.WhileStatementContext ctx) {
        LangType conditionType = visit(ctx.expression());
        if (conditionType != LangType.BOOL && conditionType != LangType.ERROR) {
            report(ctx.expression().getStart(), "While condition must be bool, got " + conditionType + ".");
        }

        visit(ctx.statement());
        return LangType.ERROR;
    }

    @Override
    public LangType visitAssignment(PjpLangParser.AssignmentContext ctx) {
        var lSide = ctx.lSide();
        String id = lSide.ID().getText();
        LangType leftType = symbols.get(id);
        if (leftType == null) {
            report(lSide.ID().getSymbol(), "Variable '" + id + "' must be declared before assignment.");
            leftType = LangType.ERROR;
        }

        LangType targetType = leftType;
        if (lSide.expression() == null) {
            if (isArrayType(leftType)) {
                report(lSide.ID().getSymbol(), "Array '" + id + "' must be indexed for assignment.");
                targetType = LangType.ERROR;
            }
        } else {
            if (!isArrayType(leftType)) {
                report(lSide.ID().getSymbol(), "Variable '" + id + "' is not an array.");
                targetType = LangType.ERROR;
            } else {
                LangType indexType = visit(lSide.expression());
                if (indexType != LangType.INT && indexType != LangType.ERROR) {
                    report(lSide.expression().getStart(), "Array index must be INT, got " + indexType + ".");
                }
                targetType = toBaseType(leftType);
            }
        }

        LangType rightType = visit(ctx.expression());
        if (!isAssignable(targetType, rightType)) {
            if (targetType != LangType.ERROR && rightType != LangType.ERROR) {
                report(ctx.getStart(), "Cannot assign " + rightType + " to variable '" + id + "' of type " + targetType + ".");
            }
            return LangType.ERROR;
        }

        return targetType;
    }

    @Override
    public LangType visitLogicalOr(PjpLangParser.LogicalOrContext ctx) {
        return visitBooleanBinary(ctx.expression(0), ctx.expression(1), "||");
    }

    @Override
    public LangType visitLogicalAnd(PjpLangParser.LogicalAndContext ctx) {
        return visitBooleanBinary(ctx.expression(0), ctx.expression(1), "&&");
    }

    @Override
    public LangType visitLogicalNot(PjpLangParser.LogicalNotContext ctx) {
        LangType type = visit(ctx.expression());
        if (type == LangType.ERROR) {
            return LangType.ERROR;
        }
        if (type != LangType.BOOL) {
            report(ctx.getStart(), "Operator ! expects BOOL, got " + type + ".");
            return LangType.ERROR;
        }
        return LangType.BOOL;
    }

    @Override
    public LangType visitUnaryminus(PjpLangParser.UnaryminusContext ctx) {
        LangType type = visit(ctx.expression());
        if (type == LangType.ERROR) {
            return LangType.ERROR;
        }
        if (!isNumeric(type)) {
            report(ctx.getStart(), "Unary minus expects INT or FLOAT, got " + type + ".");
            return LangType.ERROR;
        }
        return type;
    }

    @Override
    public LangType visitBinaryOp(PjpLangParser.BinaryOpContext ctx) {
        LangType left = visit(ctx.expression(0));
        LangType right = visit(ctx.expression(1));
        String op = ctx.getChild(1).getText();

        if (left == LangType.ERROR || right == LangType.ERROR) {
            return LangType.ERROR;
        }

        if (".".equals(op)) {
            if (left == LangType.STRING && right == LangType.STRING) {
                return LangType.STRING;
            }
            report(ctx.getStart(), "Operator . expects STRING and STRING, got " + left + " and " + right + ".");
            return LangType.ERROR;
        }

        if (!isNumeric(left) || !isNumeric(right)) {
            report(ctx.getStart(), "Operator " + op + " expects numeric operands, got " + left + " and " + right + ".");
            return LangType.ERROR;
        }

        if (left == LangType.FLOAT || right == LangType.FLOAT) {
            return LangType.FLOAT;
        }
        return LangType.INT;
    }

    @Override
    public LangType visitMulDivOp(PjpLangParser.MulDivOpContext ctx) {
        LangType left = visit(ctx.expression(0));
        LangType right = visit(ctx.expression(1));
        String op = ctx.getChild(1).getText();

        if (left == LangType.ERROR || right == LangType.ERROR) {
            return LangType.ERROR;
        }

        if ("%".equals(op)) {
            if (left == LangType.INT && right == LangType.INT) {
                return LangType.INT;
            }
            report(ctx.getStart(), "Operator % expects INT and INT, got " + left + " and " + right + ".");
            return LangType.ERROR;
        }

        if (!isNumeric(left) || !isNumeric(right)) {
            report(ctx.getStart(), "Operator " + op + " expects numeric operands, got " + left + " and " + right + ".");
            return LangType.ERROR;
        }

        if (left == LangType.FLOAT || right == LangType.FLOAT) {
            return LangType.FLOAT;
        }
        return LangType.INT;
    }

    @Override
    public LangType visitRelationship(PjpLangParser.RelationshipContext ctx) {
        LangType left = visit(ctx.expression(0));
        LangType right = visit(ctx.expression(1));

        if (left == LangType.ERROR || right == LangType.ERROR) {
            return LangType.ERROR;
        }

        if (!isNumeric(left) || !isNumeric(right)) {
            report(ctx.getStart(), "Operators < and > expect numeric operands, got " + left + " and " + right + ".");
            return LangType.ERROR;
        }

        return LangType.BOOL;
    }

    @Override
    public LangType visitComparison(PjpLangParser.ComparisonContext ctx) {
        LangType left = visit(ctx.expression(0));
        LangType right = visit(ctx.expression(1));

        if (left == LangType.ERROR || right == LangType.ERROR) {
            return LangType.ERROR;
        }

        if (left == LangType.STRING && right == LangType.STRING) {
            return LangType.BOOL;
        }

        if (isNumeric(left) && isNumeric(right)) {
            return LangType.BOOL;
        }

        report(ctx.getStart(), "Operators == and != expect comparable operands (numeric or string), got " + left + " and " + right + ".");
        return LangType.ERROR;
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
        var lSide= ctx.lSide();
        String id = lSide.ID().getText();
        LangType type = symbols.get(id);
        if (type == null) {
            report(lSide.ID().getSymbol(), "Variable '" + id + "' must be declared before use.");
            return LangType.ERROR;
        }

        if (lSide.expression() == null) {
            if (isArrayType(type)) {
                report(lSide.ID().getSymbol(), "Array '" + id + "' must be indexed");
                return LangType.ERROR;
            }
            return type; // scalar type
        }

        // we already know it's an array here
        if (!isArrayType(type)) {
            report(lSide.ID().getSymbol(), "Variable '" + id + "' is not an array");
            return LangType.ERROR;
        }

        LangType expType = visit(lSide.expression());
        if (expType != LangType.INT && expType != LangType.ERROR) {
            report(lSide.ID().getSymbol(), "Array index must be a number");
            return LangType.ERROR;
        }

        return toBaseType(type);
    }

    @Override
    public LangType visitLiteral(PjpLangParser.LiteralContext ctx) {
        if (ctx.INT() != null) {
            return LangType.INT;
        }
        if (ctx.FLOAT() != null) {
            return LangType.FLOAT;
        }
        if (ctx.BOOL() != null) {
            return LangType.BOOL;
        }
        return LangType.STRING;
    }

    private LangType visitBooleanBinary(PjpLangParser.ExpressionContext leftExpr,
                                        PjpLangParser.ExpressionContext rightExpr,
                                        String op) {
        LangType left = visit(leftExpr);
        LangType right = visit(rightExpr);

        if (left == LangType.ERROR || right == LangType.ERROR) {
            return LangType.ERROR;
        }

        if (left != LangType.BOOL || right != LangType.BOOL) {
            report(leftExpr.getStart(), "Operator " + op + " expects BOOL and BOOL, got " + left + " and " + right + ".");
            return LangType.ERROR;
        }

        return LangType.BOOL;
    }

    private LangType parseDeclaredType(PjpLangParser.TypeContext ctx) {
        return switch (ctx.getText()) {
            case "int" -> LangType.INT;
            case "float" -> LangType.FLOAT;
            case "bool" -> LangType.BOOL;
            case "string" -> LangType.STRING;
            default -> {
                report(ctx.getStart(), "Unknown type '" + ctx.getText() + "'.");
                yield LangType.ERROR;
            }
        };
    }

    private boolean isNumeric(LangType type) {
        return type == LangType.INT || type == LangType.FLOAT;
    }

    private boolean isAssignable(LangType target, LangType source) {
        if (target == LangType.ERROR || source == LangType.ERROR) {
            return true;
        }

        if (target == source) {
            return true;
        }

        return target == LangType.FLOAT && source == LangType.INT;
    }

    private LangType toArrayType(LangType scalarType) {
        return switch (scalarType) {
            case INT -> LangType.INT_ARR;
            case FLOAT -> LangType.FLOAT_ARR;
            case BOOL -> LangType.BOOL_ARR;
            case STRING -> LangType.STRING_ARR;
            default -> LangType.ERROR;
        };
    }

    private LangType toBaseType(LangType arrayType) {
        return switch (arrayType) {
            case INT_ARR -> LangType.INT;
            case FLOAT_ARR -> LangType.FLOAT;
            case BOOL_ARR -> LangType.BOOL;
            case STRING_ARR -> LangType.STRING;
            default -> arrayType;
        };
    }

    private boolean isArrayType(LangType type) {
        return type == LangType.BOOL_ARR || type == LangType.FLOAT_ARR || type == LangType.STRING_ARR || type == LangType.INT_ARR;
    }

    private void report(Token token, String message) {
        errors.add("line " + token.getLine() + ":" + token.getCharPositionInLine() + " " + message);
    }
}

