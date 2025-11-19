package codigo;
import static codigo.Tokens.*;
import java_cup.runtime.Symbol;

%%
%class Lexer
%unicode
%cup
%line
%column
%type Symbol

%{
    private Symbol symbol(int type) {
        return new Symbol(type, yyline, yycolumn, yytext());
    }
    
    private Symbol symbol(int type, Object value) {
        return new Symbol(type, yyline, yycolumn, value);
    }
%}

FinLinea        = \r|\n|\r\n
EspacioBlanco   = {FinLinea} | [ \t\f]
Digito          = [0-9]

%%
/* Reglas léxicas */
"iniciar-programa"      { return symbol(sym.INICIAR_PROGRAMA, yytext()); }
"iniciar-ejecucion"     { return symbol(sym.INICIAR_EJECUCION, yytext()); }
"terminar-ejecucion"    { return symbol(sym.TERMINAR_EJECUCION, yytext()); }

"si"                    { return symbol(sym.SI, yytext()); }
"sino"                  { return symbol(sym.SINO, yytext()); }
"mientras"              { return symbol(sym.MIENTRAS, yytext()); }
"repetir"               { return symbol(sym.REPETIR, yytext()); }
"veces"                 { return symbol(sym.VECES, yytext()); }

/* Comandos Karel */
"avanzar"               { return symbol(sym.AVANZAR, yytext()); }
"girar-izquierda"       { return symbol(sym.GIRAR_IZQUIERDA, yytext()); }
"coger-zumbador"        { return symbol(sym.COGER_ZUMBADOR, yytext()); }
"dejar-zumbador"        { return symbol(sym.DEJAR_ZUMBADOR, yytext()); }
"apagarse"              { return symbol(sym.APAGARSE, yytext()); }

/* Condiciones */
"frente-libre"          { return symbol(sym.FRENTE_LIBRE, yytext()); }
"frente-bloqueado"      { return symbol(sym.FRENTE_BLOQUEADO, yytext()); }
"izquierda-libre"       { return symbol(sym.IZQUIERDA_LIBRE, yytext()); }
"izquierda-bloqueada"   { return symbol(sym.IZQUIERDA_BLOQUEADA, yytext()); }
"derecha-libre"         { return symbol(sym.DERECHA_LIBRE, yytext()); }
"derecha-bloqueada"     { return symbol(sym.DERECHA_BLOQUEADA, yytext()); }
"junto-a-zumbador"      { return symbol(sym.JUNTO_A_ZUMBADOR, yytext()); }
"no-junto-a-zumbador"   { return symbol(sym.NO_JUNTO_A_ZUMBADOR, yytext()); }

/* Símbolos */
"("                     { return symbol(sym.PARENTESIS_IZQ, yytext()); }
")"                     { return symbol(sym.PARENTESIS_DER, yytext()); }
"{"                     { return symbol(sym.LLAVE_IZQ, yytext()); }
"}"                     { return symbol(sym.LLAVE_DER, yytext()); }
";"                     { return symbol(sym.PUNTO_Y_COMA, yytext()); }

/* Token con valor */
{Digito}+               { return symbol(sym.NUMERO, Integer.parseInt(yytext())); }

/* Espacios en blanco */
{EspacioBlanco}         { /* Ignorar */ }

/* Error léxico */
[^] { 
    System.err.println("Error léxico: '" + yytext() + "' en línea " + (yyline+1) + ", columna " + (yycolumn+1));
    return symbol(sym.ERROR, yytext()); 
}