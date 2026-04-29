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
    | 'for' '(' forInit? ';' forCond? ';' forUpdate? ')' statement # ForStatement
    ;

type: 'int' | 'float' | 'bool' | 'string' ;
idList: ID (',' ID)* ;
expressionList: expression (',' expression)* ;

forInit: type idList | expression ;
forCond: expression ;
forUpdate: expression ;

expression:
    '-' expression # Unaryminus
    | '!' expression # LogicalNot
    | expression ('*' | '/' | '%') expression # MulDivOp
    | expression ('+' | '-' | '.') expression # BinaryOp
    | expression ('>' | '<') expression # Relationship
    | expression ('!=' | '==') expression # Comparison
    | expression '&&' expression # LogicalAnd
    | expression '||' expression # LogicalOr
    | <assoc=right> ID '=' expression # Assignment
    | '(' expression ')' # Parentheses
    | literal # LiteralExpr
    | ID # VariableExpr
    ;

literal: INT | FLOAT | BOOL | STRING ;

// LEXER rules

// keywords
IF: 'if' ;
ELSE: 'else' ;
WHILE: 'while' ;
READ: 'read' ;
WRITE: 'write' ;

// literals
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