// Define a grammar called T
grammar T;


script : statement (statement)* EOF
    ;

statement : tag ';'
    ;

tag : public_tag | pvt_tag ;

public_tag : '(' public_group ',' public_element ')' ;
pvt_tag : '(' pvt_group ',' pvt_element ')' ;

pvt_group : PVT_GROUP ;
public_group : PUBLIC_GROUP ;
pvt_element : PVT_ELEMENT ;
public_element : PUBLIC_ELEMENT ;

PVT_ELEMENT	:	 '[' PVT_BLOCK_OWNER_IDENT ']' HEXDIGIT HEXDIGIT;
PUBLIC_ELEMENT : (EVEN_HEXDIGIT | ODD_HEXDIGIT) (EVEN_HEXDIGIT | ODD_HEXDIGIT) (EVEN_HEXDIGIT | ODD_HEXDIGIT) (EVEN_HEXDIGIT | ODD_HEXDIGIT);
PVT_GROUP      : (EVEN_HEXDIGIT | ODD_HEXDIGIT) (EVEN_HEXDIGIT | ODD_HEXDIGIT) (EVEN_HEXDIGIT | ODD_HEXDIGIT) ODD_HEXDIGIT ;
PUBLIC_GROUP   : (EVEN_HEXDIGIT | ODD_HEXDIGIT) (EVEN_HEXDIGIT | ODD_HEXDIGIT) (EVEN_HEXDIGIT | ODD_HEXDIGIT) EVEN_HEXDIGIT ;

PVT_BLOCK_OWNER_IDENT  : LETTER (LETTER | DIGIT | ' ')*;

fragment LETTER : ('a'..'z' | 'A'..'Z') ;

fragment DIGIT	:	('0'..'9');

fragment HEXDIGIT : ('0'..'9'|'a'..'f'|'A'..'F') ;

ODD_HEXDIGIT	:	['1','3','5','7','9', 'b', 'B', 'd', 'D', 'f', 'F'];

EVEN_HEXDIGIT	:	['0','2','4','6','8', 'a', 'A', 'c', 'C', 'e', 'E'];


//simple_tag  : SIMPLE_TAG;
//seq_tag     : SEQ_TAG;
//
//WS : [ \t\r\n]+ -> skip ; // skip spaces, tabs, newlines
//
//LEFT	:	'[';
//RIGHT	:	']';
//COMMA	:	',';
//
//NEWLINE	:	'\r'? '\n';
//
//STRING
//    :  '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
//    ;
//
//NUMBER	:	'0' | ('-'? '1'..'9' DIGIT*);
//
//TAG : SIMPLE_TAG | SEQ_TAG;
//
//TAGPATTERN
//	:	LPAREN HEXPATWORD COMMA HEXPATWORD RPAREN
//	;
//
//fragment LPAREN	:	'(';
//
//fragment RPAREN	:	')';
//
//fragment DIGIT	:	('0'..'9');
//
//fragment ODD_HEXDIGIT	:	['1','3','5','7','9', 'b', 'B', 'd', 'D', 'f', 'F'];
//
//fragment EVEN_HEXDIGIT	:	['0','2','4','6','8', 'a', 'A', 'c', 'C', 'e', 'E'];
//
//PUBLIC_GROUP	:	HEXDIGIT HEXDIGIT HEXDIGIT EVEN_HEXDIGIT;
//
//PUBLIC_ELEMENT	:	HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT;
//
////PUBLIC_SIMPLE_TAG : LPAREN WS* PUBLIC_GROUP WS* COMMA WS* PUBLIC_ELEMENT WS* RPAREN;
//PUBLIC_SIMPLE_TAG : '(' HEXDIGIT ')';
//
//PVT_GROUP	:	HEXDIGIT HEXDIGIT HEXDIGIT ODD_HEXDIGIT;
//
//PVT_ELEMENT	:	 LEFT PVT_BLOCK_OWNER_IDENT RIGHT HEXDIGIT HEXDIGIT;
//
//PVT_BLOCK_OWNER_IDENT  : LETTER (LETTER | DIGIT | ' ')*;
//
//PVT_SIMPLE_TAG : LPAREN WS? PVT_GROUP WS? COMMA WS? PVT_ELEMENT WS? RPAREN;
//
//SIMPLE_TAG : PUBLIC_SIMPLE_TAG | PVT_SIMPLE_TAG;
//
//SEQ_TAG : LPAREN WS? SIMPLE_TAG WS? COMMA WS? SIMPLE_TAG WS? (COMMA WS? SIMPLE_TAG )* WS? RPAREN;
//
//IDENT : LETTER (LETTER | DIGIT)*;
//
//fragment HEXWORD
//	:	HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT;
//
//HEXDIGIT : ('0'..'9'|'a'..'f'|'A'..'F') ;
//
//fragment HEXPATWORD
//	:	HEXPATTERN HEXPATTERN HEXPATTERN HEXPATTERN;
//
//fragment HEXPATTERN
//	:	'X' | '@' | '#' | HEXDIGIT;
//
//fragment LETTER : ('a'..'z' | 'A'..'Z') ;
//
//fragment
//ESC_SEQ
//    :   '\\' ('b'|'t'|'n'|'f'|'r'|'\"'|'\''|'\\')
//    |   UNICODE_ESC
//    |   OCTAL_ESC
//    ;
//
//fragment
//OCTAL_ESC
//    :   '\\' ('0'..'3') ('0'..'7') ('0'..'7')
//    |   '\\' ('0'..'7') ('0'..'7')
//    |   '\\' ('0'..'7')
//    ;
//
//fragment
//UNICODE_ESC
//    :   '\\' 'u' HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT
//    ;
