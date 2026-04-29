grammar PjpLang;

// PARSER rules
program: statement* EOF ;

statement:
    ';' # EmptyStatement
    | type idList ';' # DeclarationStatement
    | expression ';' # ExpressionStatment
    | 'read' idList ';' # ReadStatement
    | 'write' expressionList ';' # WriteStatement
    | '{' statement* '}' # BlockStatement
    | 'if' '(' expression ')' statement ('else' statement)? # IfStatement
    | 'while' '(' expression ')' statement # WhileStatement
    ;

type: INT_T | FLOAT_T | BOOL_T | STRING_T ;

idList: idDecl (',' idDecl)* ;
idDecl: ID | ID '[' INT ']' ;
expressionList: expression (',' expression)* ;

lSide : ID | ID '[' expression ']' ;

// vyrazy, ktere maji nejaky vysledek
expression:
    '-' expression # Unaryminus
    | '!' expression # LogicalNot
    | expression ('*' | '/' | '%') expression # MulDivOp
    | expression ('+' | '-' | '.') expression # BinaryOp
    | expression ('>' | '<') expression # Relationship
    | expression ('!=' | '==') expression # Comparison
    | expression '&&' expression # LogicalAnd
    | expression '||' expression # LogicalOr
    | <assoc=right> lSide '=' expression # Assignment
    | '(' expression ')' # Parentheses
    | literal # LiteralExpr
    | lSide # VariableExpr
    ;

literal: INT | FLOAT | BOOL | STRING ;

// LEXER rules

// keywords
IF: 'if' ;
ELSE: 'else' ;
WHILE: 'while' ;
READ: 'read' ;
WRITE: 'write' ;

INT_T: 'int' ;
FLOAT_T: 'float' ;
BOOL_T: 'bool' ;
STRING_T: 'string' ;

// literals (actual values)
FLOAT: [0-9]+ '.' [0-9]* ;
INT: [0-9]+ ;
BOOL: 'true' | 'false' ;
STRING: '"' .*? '"' ;

// id
ID: [a-zA-Z] [a-zA-Z0-9]* ;

// skips
COMMENT: '//' ~[\r\n]* -> skip;
WS: [ \n\t\r]+ -> skip ;

// ~ - ignore everything except []
// + - 1+ occurances
// * - 0+ occurances
// ? - match the closes next terminal
// . - all characters