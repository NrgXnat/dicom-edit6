
grammar Wildcard;

script	:	separator? EOF
	|	separator? statement (separator statement)* separator? EOF
	;

separator
	:	(COMMENT? NEWLINE)+
	;

COMMENT
    :   '//' ~('\n'|'\r')*
    ;

NEWLINE	:	'\r'? '\n';

statement : tag | integer ;

pvt_tag : '(' odd_hexword ',' hexword ')' ;
public_tag : '(' even_hexword ',' hexword ')' ;
wildcard_tag : '(' wildcard_hexword ',' hexword ')' ;
tag : pvt_tag | public_tag | wildcard_tag;

integer : INTEGER ;

 ODD_HEXDIGIT  :	[13579bBdDfF];

 EVEN_HEXDIGIT :	[02468aAcCeE];

 HEXDIGIT_WILDCARD : [Xx];

 odd_hexdigit  :	ODD_HEXDIGIT;

 even_hexdigit :	EVEN_HEXDIGIT;

 hexdigit_wildcard : HEXDIGIT_WILDCARD;

 hexdigit : odd_hexdigit | even_hexdigit | hexdigit_wildcard;

 even_hexword : hexdigit hexdigit hexdigit even_hexdigit ;
 odd_hexword  : hexdigit hexdigit hexdigit odd_hexdigit ;
 wildcard_hexword  : hexdigit hexdigit hexdigit hexdigit_wildcard ;
 hexword      : even_hexword | odd_hexword | wildcard_hexword;

INTEGER	:	'0' | ('-'? '1'..'9' DIGIT*);

fragment DIGIT	: ('0'..'9');



