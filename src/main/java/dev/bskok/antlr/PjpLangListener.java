// Generated from PjpLang.g4 by ANTLR 4.13.2
package dev.bskok.antlr;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link PjpLangParser}.
 */
public interface PjpLangListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(PjpLangParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(PjpLangParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by the {@code EmptyStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterEmptyStatement(PjpLangParser.EmptyStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code EmptyStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitEmptyStatement(PjpLangParser.EmptyStatementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code DeclarationStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterDeclarationStatement(PjpLangParser.DeclarationStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code DeclarationStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitDeclarationStatement(PjpLangParser.DeclarationStatementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ExpressionStatment}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterExpressionStatment(PjpLangParser.ExpressionStatmentContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ExpressionStatment}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitExpressionStatment(PjpLangParser.ExpressionStatmentContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ReadStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterReadStatement(PjpLangParser.ReadStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ReadStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitReadStatement(PjpLangParser.ReadStatementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code WriteStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterWriteStatement(PjpLangParser.WriteStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code WriteStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitWriteStatement(PjpLangParser.WriteStatementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code BlockStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterBlockStatement(PjpLangParser.BlockStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code BlockStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitBlockStatement(PjpLangParser.BlockStatementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code IfStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterIfStatement(PjpLangParser.IfStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code IfStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitIfStatement(PjpLangParser.IfStatementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code WhileStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterWhileStatement(PjpLangParser.WhileStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code WhileStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitWhileStatement(PjpLangParser.WhileStatementContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ForStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterForStatement(PjpLangParser.ForStatementContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ForStatement}
	 * labeled alternative in {@link PjpLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitForStatement(PjpLangParser.ForStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#type}.
	 * @param ctx the parse tree
	 */
	void enterType(PjpLangParser.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#type}.
	 * @param ctx the parse tree
	 */
	void exitType(PjpLangParser.TypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#idList}.
	 * @param ctx the parse tree
	 */
	void enterIdList(PjpLangParser.IdListContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#idList}.
	 * @param ctx the parse tree
	 */
	void exitIdList(PjpLangParser.IdListContext ctx);
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#expressionList}.
	 * @param ctx the parse tree
	 */
	void enterExpressionList(PjpLangParser.ExpressionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#expressionList}.
	 * @param ctx the parse tree
	 */
	void exitExpressionList(PjpLangParser.ExpressionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#forInit}.
	 * @param ctx the parse tree
	 */
	void enterForInit(PjpLangParser.ForInitContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#forInit}.
	 * @param ctx the parse tree
	 */
	void exitForInit(PjpLangParser.ForInitContext ctx);
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#forCond}.
	 * @param ctx the parse tree
	 */
	void enterForCond(PjpLangParser.ForCondContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#forCond}.
	 * @param ctx the parse tree
	 */
	void exitForCond(PjpLangParser.ForCondContext ctx);
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#forUpdate}.
	 * @param ctx the parse tree
	 */
	void enterForUpdate(PjpLangParser.ForUpdateContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#forUpdate}.
	 * @param ctx the parse tree
	 */
	void exitForUpdate(PjpLangParser.ForUpdateContext ctx);
	/**
	 * Enter a parse tree produced by the {@code LogicalNot}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterLogicalNot(PjpLangParser.LogicalNotContext ctx);
	/**
	 * Exit a parse tree produced by the {@code LogicalNot}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitLogicalNot(PjpLangParser.LogicalNotContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Assignment}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterAssignment(PjpLangParser.AssignmentContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Assignment}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitAssignment(PjpLangParser.AssignmentContext ctx);
	/**
	 * Enter a parse tree produced by the {@code MulDivOp}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterMulDivOp(PjpLangParser.MulDivOpContext ctx);
	/**
	 * Exit a parse tree produced by the {@code MulDivOp}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitMulDivOp(PjpLangParser.MulDivOpContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Comparison}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterComparison(PjpLangParser.ComparisonContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Comparison}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitComparison(PjpLangParser.ComparisonContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Relationship}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterRelationship(PjpLangParser.RelationshipContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Relationship}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitRelationship(PjpLangParser.RelationshipContext ctx);
	/**
	 * Enter a parse tree produced by the {@code LogicalAnd}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterLogicalAnd(PjpLangParser.LogicalAndContext ctx);
	/**
	 * Exit a parse tree produced by the {@code LogicalAnd}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitLogicalAnd(PjpLangParser.LogicalAndContext ctx);
	/**
	 * Enter a parse tree produced by the {@code LiteralExpr}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterLiteralExpr(PjpLangParser.LiteralExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code LiteralExpr}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitLiteralExpr(PjpLangParser.LiteralExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code VariableExpr}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterVariableExpr(PjpLangParser.VariableExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code VariableExpr}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitVariableExpr(PjpLangParser.VariableExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Parentheses}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterParentheses(PjpLangParser.ParenthesesContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Parentheses}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitParentheses(PjpLangParser.ParenthesesContext ctx);
	/**
	 * Enter a parse tree produced by the {@code LogicalOr}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterLogicalOr(PjpLangParser.LogicalOrContext ctx);
	/**
	 * Exit a parse tree produced by the {@code LogicalOr}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitLogicalOr(PjpLangParser.LogicalOrContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Unaryminus}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterUnaryminus(PjpLangParser.UnaryminusContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Unaryminus}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitUnaryminus(PjpLangParser.UnaryminusContext ctx);
	/**
	 * Enter a parse tree produced by the {@code BinaryOp}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void enterBinaryOp(PjpLangParser.BinaryOpContext ctx);
	/**
	 * Exit a parse tree produced by the {@code BinaryOp}
	 * labeled alternative in {@link PjpLangParser#expression}.
	 * @param ctx the parse tree
	 */
	void exitBinaryOp(PjpLangParser.BinaryOpContext ctx);
	/**
	 * Enter a parse tree produced by {@link PjpLangParser#literal}.
	 * @param ctx the parse tree
	 */
	void enterLiteral(PjpLangParser.LiteralContext ctx);
	/**
	 * Exit a parse tree produced by {@link PjpLangParser#literal}.
	 * @param ctx the parse tree
	 */
	void exitLiteral(PjpLangParser.LiteralContext ctx);
}