
grammar DE;

//script : statement (statement)* EOF ;
script	:	separator* EOF
	|	separator* statement (separator* statement)* separator* EOF
	;

separator
//	:	(COMMENT? NEWLINE)+
	: NEWLINE
	| COMMENT
	;


//statement : COMMENT | tag ';' WS*;
statement
	:	action
//	|	constraint action -> ^(CONSTRAINED action constraint)
//	|	initialization
//	|	description
	;

action
	:	assignment
//	|	deletion
//	|	echo
    ;

assignment
	:	lvalue ':=' value
//	|	TAG ':=' NEW ID
//	|	TAG ':=' NEW ID LEFT termlist RIGHT
	;

lvalue
	:	tag
//	|	tagpatternpath
//	|	nestabletag
	;

value	:	term
	;

term
    :	STRING
	|	number
	|	tag
	|	function
	|	ID
	;

number : NUMBER ;

termlist
	:	term (',' term)*
	;

function
    : ID '(' termlist ')'
    ;

tag : public_tag | pvt_tag | sequence ;

public_tag : '(' public_group ',' public_element ')' ;
pvt_tag    : '(' pvt_group ',' pvt_element ')' ;

sequence : '(' tag (',' tag)+ ')' ;

public_group   : EVEN_HEXWORD ;
pvt_group      : ODD_HEXWORD ;
public_element : EVEN_HEXWORD | ODD_HEXWORD;
pvt_element    : PVT_ELEMENT ;

EVEN_HEXWORD : HEXDIGIT HEXDIGIT HEXDIGIT EVEN_HEXDIGIT ;
ODD_HEXWORD  : HEXDIGIT HEXDIGIT HEXDIGIT ODD_HEXDIGIT ;
PVT_ELEMENT  : '[' IDENT ']' HEXDIGIT HEXDIGIT ;

ODD_HEXDIGIT  :	[13579bBdDfF];

EVEN_HEXDIGIT :	[02468aAcCeE];

HEXDIGIT : ODD_HEXDIGIT | EVEN_HEXDIGIT ;

IDENT  : LETTER (LETTER | DIGIT | ' ')*;

ID  :	('a'..'z'|'A'..'Z'|'_') ('a'..'z'|'A'..'Z'|'0'..'9'|'_')*
    ;

WS : [ \t\r\n]+ -> skip ; // skip spaces, tabs, newlines

fragment LETTER : ('a'..'z' | 'A'..'Z') ;

fragment DIGIT	: ('0'..'9');

COMMENT
    :   '//' ~('\n'|'\r')*
    ;

NEWLINE	:	'\r'? '\n';

STRING
    :  '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
    ;

NUMBER	:	'0' | ('-'? '1'..'9' DIGIT*);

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

