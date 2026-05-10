package com.mgorozii;

import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;

%%

%class TiltGeneratedLexer
%public
%implements com.intellij.lexer.FlexLexer
%unicode
%function advance
%type IElementType

WHITE_SPACE=[ \t\n\r\f]+
// Restrict IDENTIFIER to ASCII to prevent tilt lsp crashes on non-ASCII characters during completion.
IDENTIFIER=[a-zA-Z_][a-zA-Z0-9_]*
NUMBER=[0-9]+(\.[0-9]+)?
TRIPLE_DOUBLE_QUOTED_STRING=\"\"\"([^\"\\]|\\.|(\"{1,2}[^\"\\]))*\"\"\"
TRIPLE_SINGLE_QUOTED_STRING=\'\'\'([^\'\\]|\\.|(\'{1,2}[^\'\\]))*\'\'\'
STRING=\"([^\"\\\n\r]|\\.)*\"|\'([^\'\\\n\r]|\\.)*\'
COMMENT=\#[^\r\n]*

%%

{WHITE_SPACE} { return TokenType.WHITE_SPACE; }
{COMMENT} { return TiltTokenTypes.COMMENT; }
{TRIPLE_DOUBLE_QUOTED_STRING} | {TRIPLE_SINGLE_QUOTED_STRING} { return TiltTokenTypes.STRING; }
{STRING} { return TiltTokenTypes.STRING; }
\" | \' { return TiltTokenTypes.STRING; }
{NUMBER} { return TiltTokenTypes.NUMBER; }

"(" { return TiltTokenTypes.LPAR; }
")" { return TiltTokenTypes.RPAR; }
"[" { return TiltTokenTypes.LBRACK; }
"]" { return TiltTokenTypes.RBRACK; }
"{" { return TiltTokenTypes.LBRACE; }
"}" { return TiltTokenTypes.RBRACE; }

"def"|"for"|"if"|"load"|"return"|"else"|"elif"|"lambda"|"in"|"and"|"or"|"not"|"break"|"continue"|"pass" { return TiltTokenTypes.KEYWORD; }
"k8s_yaml"|"docker_build"|"local_resource"|"k8s_resource"|"helm"|"load_dynamic" { return TiltTokenTypes.BUILTIN; }
{IDENTIFIER} { return TiltTokenTypes.IDENTIFIER; }
","|":"|"." { return TiltTokenTypes.PUNCTUATION; }
"="|"+"|"-"|"*"|"/"|"%"|"!"|"<"|">" { return TiltTokenTypes.OPERATOR; }
. { return TokenType.BAD_CHARACTER; }
