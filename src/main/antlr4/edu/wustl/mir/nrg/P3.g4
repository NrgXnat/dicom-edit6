
grammar P3;

script : statement (statement)* EOF ;

statement : COMMENT | tag ';' WS*;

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

WS : [ \t\r\n]+ -> skip ; // skip spaces, tabs, newlines

fragment LETTER : ('a'..'z' | 'A'..'Z') ;

fragment DIGIT	: ('0'..'9');

COMMENT
    :   '//' ~('\n'|'\r')*
    ;

STRING
    :  '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
    ;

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

