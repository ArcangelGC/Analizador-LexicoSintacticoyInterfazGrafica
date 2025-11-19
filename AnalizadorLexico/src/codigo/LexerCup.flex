package codigo;
import java_cup.runtime.*;
import java_cup.runtime.Symbol;
import codigo.sym;
import java.util.ArrayList;
import java.util.List;

%%
%class LexerCup
%unicode
%cup
%full
%char
%line
%column
%type Symbol

%{
    public static class TokenInfo {
        public final String lexema;
        public final int linea;
        public final int columna;
        public final Object valor;
        
        public TokenInfo(String lexema, int line, int column) {
            this(lexema, line, column, null);
        }
        
        public TokenInfo(String lexema, int line, int column, Object valor) {
            this.lexema = lexema;
            this.linea = line;
            this.columna = column;
            this.valor = valor;
        }
    }

    private boolean eofSent = false;
    private List<String> erroresLexicos = new ArrayList<>();

    public List<String> getErroresLexicos() {
        return erroresLexicos;
    }

    private void agregarErrorLexico(String mensaje) {
        String error = "Error léxico en línea " + (yyline + 1) + 
                      ", columna " + (yycolumn + 1) + ": " + mensaje;
        erroresLexicos.add(error);
        System.err.println(error);
    }

    private Symbol symbol(int type) {
        TokenInfo tokenInfo = new TokenInfo(yytext(), yyline, yycolumn);
        return new Symbol(type, tokenInfo);
    }
    
    private Symbol symbol(int type, Object value) {
        TokenInfo tokenInfo = new TokenInfo(yytext(), yyline, yycolumn, value);
        return new Symbol(type, tokenInfo);
    }
%}

FinLinea        = \r|\n|\r\n
EspacioBlanco   = {FinLinea} | [ \t\f]
Digito          = [0-9]
Palabra         = [a-zA-ZáéíóúÁÉÍÓÚñÑ\-]+

%%

<<EOF>> {
    if (!eofSent) {
        eofSent = true;
        return symbol(sym.EOF);
    }
    return new Symbol(sym.EOF);
}

{EspacioBlanco}         { /* Ignorar espacios en blanco */ }

"iniciar-programa"      { return symbol(sym.INICIAR_PROGRAMA); }
"iniciar-ejecucion"     { return symbol(sym.INICIAR_EJECUCION); }
"terminar-ejecucion"    { return symbol(sym.TERMINAR_EJECUCION); }

"si"                    { return symbol(sym.SI); }
"sino"                  { return symbol(sym.SINO); }
"mientras"              { return symbol(sym.MIENTRAS); }
"repetir"               { return symbol(sym.REPETIR); }
"veces"                 { return symbol(sym.VECES); }

"avanzar"               { return symbol(sym.AVANZAR); }
"girar-izquierda"       { return symbol(sym.GIRAR_IZQUIERDA); }
"coger-zumbador"        { return symbol(sym.COGER_ZUMBADOR); }
"dejar-zumbador"        { return symbol(sym.DEJAR_ZUMBADOR); }
"apagarse"              { return symbol(sym.APAGARSE); }

"frente-libre"          { return symbol(sym.FRENTE_LIBRE); }
"frente-bloqueado"      { return symbol(sym.FRENTE_BLOQUEADO); }
"izquierda-libre"       { return symbol(sym.IZQUIERDA_LIBRE); }
"izquierda-bloqueada"   { return symbol(sym.IZQUIERDA_BLOQUEADA); }
"derecha-libre"         { return symbol(sym.DERECHA_LIBRE); }
"derecha-bloqueada"     { return symbol(sym.DERECHA_BLOQUEADA); }
"junto-a-zumbador"      { return symbol(sym.JUNTO_A_ZUMBADOR); }
"no-junto-a-zumbador"   { return symbol(sym.NO_JUNTO_A_ZUMBADOR); }

"("                     { return symbol(sym.PARENTESIS_IZQ); }
")"                     { return symbol(sym.PARENTESIS_DER); }
"{"                     { return symbol(sym.LLAVE_IZQ); }
"}"                     { return symbol(sym.LLAVE_DER); }
";"                     { return symbol(sym.PUNTO_Y_COMA); }

{Digito}+               { return symbol(sym.NUMERO, Integer.parseInt(yytext())); }

/* Manejo de errores léxicos */
{Palabra} {
    if (yytext().matches("(si|sino|mientras|repetir|veces)")) {
        agregarErrorLexico("Palabra reservada incompleta: '" + yytext() + "'");
        return symbol(sym.ERROR);
    } else {
        agregarErrorLexico("Identificador no permitido: '" + yytext() + "'");
        return symbol(sym.ERROR);
    }
}

. {
    agregarErrorLexico("Símbolo no reconocido: '" + yytext() + "'");
    return symbol(sym.ERROR);
}