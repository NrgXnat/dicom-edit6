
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
	|	export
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

// split the lvalues into subtype to better leverage the parsing.
lvalue
//	:	public_tag     # publicTagLvalue
//	|	pvt_tag        # pvtTagLvalue
//	|	sequence       # sequeneLvalue
	:	tagpath       # tagpathLvalue
	;

value	:	term
	;

term
	:	number      # numberTerm
    |	STRING      # stringTerm
	|	tagpath     # tagPathTerm
	|	function    # functionTerm
	|	ID          # idTerm
	;

number : INTEGER # intvalue
       | FLOAT   # floatvalue;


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
	:	DESCRIBE ID STRING          # describeNamedVariable
	|	DESCRIBE ID HIDDEN_TOKEN    # descibeHiddenVariable
	;

export : EXPORT ID STRING ;

tag
    : public_tag
    | pvt_tag
    ;

element: public_tag | pvt_tag ;
seq_element: (element itemnumber?) | seq_wildcard ;

//tagpath: element | ((seq_element '/')+ element) ;
tagpath: (element | seq_element) | ((seq_element '/')+ (element | seq_element)) ;

// had to move this into itemnumber parse rule.  INTEGER confused the number parse rule.
//ITEMNUMBER: INTEGER | ITEM_WILDCARD ;
itemnumber: '[' (INTEGER | ITEM_WILDCARD) ']';

seq_wildcard: SEQ_WILDCARD;

public_tag : PUBLIC_GROUP ',' PUBLIC_ELEMENT ;
pvt_tag    : PVT_GROUP ',' PVT_ELEMENT ;


PUBLIC_GROUP   : '(' EVEN_HEXWORD ;
PVT_GROUP      : '(' ODD_HEXWORD ;
PUBLIC_ELEMENT : HEXWORD ')';
PVT_ELEMENT    : '[' ID ']' HEXDIGIT HEXDIGIT ')';
//PVT_ELEMENT    : '[' PVT_CREATOR_ID ']' HEXDIGIT HEXDIGIT ')';

HEXDIGIT_WILDCARD: [Xx] ;

ITEM_WILDCARD : [%] ;
SEQ_WILDCARD : [*?+.] ;

WS : [ \t]+ -> skip ; // skip spaces, tabs

COMMA : ',' ;

ECHO : 'echo' ;
CONSTRAINS :	':';
EQUALS	:	'=';
MATCHES	:	'~';
ASSIGN	:	':=';
DESCRIBE:	'describe';
HIDDEN_TOKEN	:	'hidden';
EXPORT  :	'export';

//INTEGER	:	'0' | ('-'? '1'..'9' DIGIT*);
INTEGER	:	'0' | ('-'? NON_ZERO_DIGIT DIGIT*);
FLOAT:  '-'? ( '0' '.' DIGIT+ | NON_ZERO_DIGIT DIGIT* '.' DIGIT+) ;

ID  :	(LETTER|'_') (LETTER|DIGIT|'_')*
    ;

//IDENT  : LETTER (LETTER | DIGIT | '_')*;
//PVT_CREATOR_ID  : LETTER (LETTER | DIGIT | '_' | ' ')*;

COMMENT
    :   '//' ~('\n'|'\r')*
    ;

NEWLINE	:	'\r'? '\n';

STRING
    :  '"' ( ESC_SEQ | ~('\\'|'"') )* '"'
    ;

fragment ODD_HEXDIGIT  :	[13579bBdDfF] | [#];

fragment EVEN_HEXDIGIT :	[02468aAcCeE] | [@];

fragment HEXDIGIT : ODD_HEXDIGIT | EVEN_HEXDIGIT | HEXDIGIT_WILDCARD ;

fragment EVEN_HEXWORD : HEXDIGIT HEXDIGIT HEXDIGIT EVEN_HEXDIGIT ;
fragment ODD_HEXWORD  : HEXDIGIT HEXDIGIT HEXDIGIT ODD_HEXDIGIT ;
fragment HEXWORD      : HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT ;

fragment LETTER : ('a'..'z' | 'A'..'Z') ;

fragment DIGIT	: ('0' | NON_ZERO_DIGIT);
fragment NON_ZERO_DIGIT : [1-9] ;

fragment ESC_SEQ
    :   '\\' ('b'|'t'|'n'|'f'|'r'|'\"'|'\''|'\\')
    |   UNICODE_ESC
    |   OCTAL_ESC
    ;

fragment OCTAL_ESC
    :   '\\' ('0'..'3') ('0'..'7') ('0'..'7')
    |   '\\' ('0'..'7') ('0'..'7')
    |   '\\' ('0'..'7')
    ;

fragment UNICODE_ESC
    :   '\\' 'u' HEXDIGIT HEXDIGIT HEXDIGIT HEXDIGIT
    ;
