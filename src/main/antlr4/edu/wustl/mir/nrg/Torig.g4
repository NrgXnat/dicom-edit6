// Define a grammar called T
grammar Torig;

r  : 'hello' ID ;         // match keyword hello followed by an identifier
ID : [a-z]+ ;             // match lower-case identifiers
WS : [ \t\r\n]+ -> skip ; // skip spaces, tabs, newlines
fragment LETTER : ('a'..'z' | 'A'..'Z') ;
INTEGER : DIGIT+ ;
IDENT : LETTER (LETTER | DIGIT)*;
//WS : (' ' | '\t' | '\n' | '\r' | '\f')+ {$channel = HIDDEN;};

script : statement (statement)* EOF
    ;

statement : tag ';'
    ;

tag : simple_tag | seq_tag;

simple_tag  : SIMPLE_TAG;
seq_tag     : SEQ_TAG;

LEFT	:	'[';
RIGHT	:	']';
COMMA	:	',';

NEWLINE	:	'\r'? '\n';

STRING
    :  '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
    ;

NUMBER	:	'0' | ('-'? '1'..'9' DIGIT*);

TAG : SIMPLE_TAG | SEQ_TAG;

TAGPATTERN
	:	LPAREN HEXPATWORD COMMA HEXPATWORD RPAREN
	;

fragment LPAREN	:	'(';

fragment RPAREN	:	')';

fragment DIGIT	:	('0'..'9');

fragment ODD_HEXDIGIT	:	['1','3','5','7','9', 'b', 'B', 'd', 'D', 'f', 'F'];

fragment EVEN_HEXDIGIT	:	['0','2','4','6','8', 'a', 'A', 'c', 'C', 'e', 'E'];

PUBLIC_GROUP	:	HEXDIGIT HEXDIGIT HEXDIGIT EVEN_HEXDIGIT;

PUBLIC_ELEMENT	:	HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT;

PUBLIC_SIMPLE_TAG : LPAREN WS? PUBLIC_GROUP WS? COMMA WS? PUBLIC_ELEMENT WS? RPAREN;

PVT_GROUP	:	HEXDIGIT HEXDIGIT HEXDIGIT ODD_HEXDIGIT;

PVT_ELEMENT	:	 LEFT PVT_BLOCK_OWNER_IDENT RIGHT HEXDIGIT HEXDIGIT;

PVT_BLOCK_OWNER_IDENT  : LETTER (LETTER | DIGIT | ' ')*;

PVT_SIMPLE_TAG : LPAREN WS? PVT_GROUP WS? COMMA WS? PVT_ELEMENT WS? RPAREN;

SIMPLE_TAG : PUBLIC_SIMPLE_TAG | PVT_SIMPLE_TAG;

SEQ_TAG : LPAREN WS? SIMPLE_TAG WS? COMMA WS? SIMPLE_TAG WS? (COMMA WS? SIMPLE_TAG )* WS? RPAREN;

fragment HEXWORD
	:	HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT;

fragment HEXDIGIT : ('0'..'9'|'a'..'f'|'A'..'F') ;

fragment HEXPATWORD
	:	HEXPATTERN HEXPATTERN HEXPATTERN HEXPATTERN;

fragment HEXPATTERN
	:	'X' | '@' | '#' | HEXDIGIT;

fragment
ESC_SEQ
    :   '\\' ('b'|'t'|'n'|'f'|'r'|'\"'|'\''|'\\')
    |   UNICODE_ESC
    |   OCTAL_ESC
    ;

fragment
OCTAL_ESC
    :   '\\' ('0'..'3') ('0'..'7') ('0'..'7')
    |   '\\' ('0'..'7') ('0'..'7')
    |   '\\' ('0'..'7')
    ;

fragment
UNICODE_ESC
    :   '\\' 'u' HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT
    ;
