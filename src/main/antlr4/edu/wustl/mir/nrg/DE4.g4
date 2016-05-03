
grammar DE4;

script	:	separator? EOF
	|	separator? statement (separator statement)* separator? EOF
	;

separator
	:	(COMMENT? NEWLINE)+
	;

statement
	:	action
	|	constraint action
	|	initialization
	|	description
	;

action
	:	assignment
	|	deletion
	|	echo
    ;

assignment
	:	lvalue ':=' value
//	|	TAG ':=' NEW ID
//	|	TAG ':=' NEW ID LEFT termlist RIGHT
	;

//lvalue
//	:	tag   # tagLvalue
////	|	tagpatternpath
////	|	nestabletag
//	;

// split the lvalues into subtype to better leverage the parsing.
lvalue
	:	public_tag     # publicTagLvalue
	|	pvt_tag        # pvtTagLvalue
	|	wildcard_tag   # wildcardTagLvalue
	|	sequence       # sequeneLvalue
	;

value	:	term
	;

term
    :	STRING      # stringTerm
	|	number      # numberTerm
	|	tag         # tagTerm
	|	function    # functionTerm
	|	ID          # idTerm
	;

number : INTEGER ;

termlist
	:	term (COMMA term)*
	;

function
    : ID '[' termlist? ']'
    ;

deletion
	: '-' lvalue
	;

echo
    :	ECHO value
	|	ECHO
	;

constraint
	:	(condition CONSTRAINS)+
	;

//condition
//	:	value EQUALS value    # conditionEquals
//	|	value MATCHES value   # conditionMatches
//	;

condition
	:	value conditionOperator value ;

conditionOperator
    :   EQUALS | MATCHES ;

initialization
	:	ID ASSIGN value
	;

description
	:	DESCRIBE ID STRING
	|	DESCRIBE ID HIDDEN
	|	EXPORT ID STRING
	;

tag
    : public_tag
    | pvt_tag
    | wildcard_tag
    | sequence
    ;

public_tag : PUBLIC_GROUP ',' PUBLIC_ELEMENT ;
pvt_tag    : PVT_GROUP ',' PVT_ELEMENT ;
wildcard_tag    : WILDCARD_GROUP ',' PUBLIC_ELEMENT ;

sequence : '(' (tag | SEQ_WILDCARD) ('/' (tag | SEQ_WILDCARD))+ ')' ;

PUBLIC_GROUP   : '(' EVEN_HEXWORD ;
PVT_GROUP      : '(' ODD_HEXWORD ;
WILDCARD_GROUP      : '(' WILDCARD_HEXWORD ;
PUBLIC_ELEMENT : HEXWORD ')';
PVT_ELEMENT    : '[' IDENT ']' HEXDIGIT HEXDIGIT ')';

fragment ODD_HEXDIGIT  :	[13579bBdDfF];

fragment EVEN_HEXDIGIT :	[02468aAcCeE];

fragment WILDCARD_HEXDIGIT : [Xx#];

fragment HEXDIGIT : ODD_HEXDIGIT | EVEN_HEXDIGIT | WILDCARD_HEXDIGIT;

fragment EVEN_HEXWORD : (ODD_HEXDIGIT | EVEN_HEXDIGIT ) (ODD_HEXDIGIT | EVEN_HEXDIGIT ) (ODD_HEXDIGIT | EVEN_HEXDIGIT ) EVEN_HEXDIGIT ;
fragment ODD_HEXWORD  : (ODD_HEXDIGIT | EVEN_HEXDIGIT ) (ODD_HEXDIGIT | EVEN_HEXDIGIT ) (ODD_HEXDIGIT | EVEN_HEXDIGIT ) ODD_HEXDIGIT ;
fragment WILDCARD_HEXWORD  : (ODD_HEXDIGIT | EVEN_HEXDIGIT | WILDCARD_HEXDIGIT) (ODD_HEXDIGIT | EVEN_HEXDIGIT | WILDCARD_HEXDIGIT) (ODD_HEXDIGIT | EVEN_HEXDIGIT | WILDCARD_HEXDIGIT) (ODD_HEXDIGIT | EVEN_HEXDIGIT |WILDCARD_HEXDIGIT) ;
fragment HEXWORD      : EVEN_HEXWORD | ODD_HEXWORD | WILDCARD_HEXWORD ;

SEQ_WILDCARD : [?*] ;

WS : [ \t]+ -> skip ; // skip spaces, tabs

COMMA : ',' ;

ECHO : 'echo' ;
CONSTRAINS :	':';
EQUALS	:	'=';
MATCHES	:	'~';
ASSIGN	:	':=';
DESCRIBE:	'describe';
HIDDEN	:	'hidden';
EXPORT  :	'export';

INTEGER	:	'0' | ('-'? '1'..'9' DIGIT*);

ID  :	('a'..'z'|'A'..'Z'|'_') ('a'..'z'|'A'..'Z'|'0'..'9'|'_')*
    ;

IDENT  : LETTER (LETTER | DIGIT | '_')*;
//IDENT  : ID ;

fragment LETTER : ('a'..'z' | 'A'..'Z') ;

fragment DIGIT	: ('0'..'9');

COMMENT
    :   '//' ~('\n'|'\r')*
    ;

NEWLINE	:	'\r'? '\n';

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
