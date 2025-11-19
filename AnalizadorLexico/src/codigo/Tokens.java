package codigo;

/**
 * Enumeración de tokens para el analizador léxico-sintáctico de Karel.
 * Incluye tokens para palabras reservadas, comandos, condiciones y símbolos.
 */
public enum Tokens {
    // --- Palabras reservadas ---
    INICIAR_PROGRAMA("iniciar-programa"),
    INICIAR_EJECUCION("iniciar-ejecucion"),  
    TERMINAR_EJECUCION("terminar-ejecucion"),
    SI("si"),
    SINO("sino"),
    MIENTRAS("mientras"),
    REPETIR("repetir"),
    VECES("veces"),
    
    // --- Comandos de Karel ---
    AVANZAR("avanzar"),
    GIRAR_IZQUIERDA("girar-izquierda"),
    COGER_ZUMBADOR("coger-zumbador"),
    DEJAR_ZUMBADOR("dejar-zumbador"),
    APAGARSE("apagarse"),
    
    // --- Condiciones ---
    FRENTE_LIBRE("frente-libre"),
    FRENTE_BLOQUEADO("frente-bloqueado"),
    IZQUIERDA_LIBRE("izquierda-libre"),
    IZQUIERDA_BLOQUEADA("izquierda-bloqueada"),
    DERECHA_LIBRE("derecha-libre"),
    DERECHA_BLOQUEADA("derecha-bloqueada"),
    JUNTO_A_ZUMBADOR("junto-a-zumbador"),
    NO_JUNTO_A_ZUMBADOR("no-junto-a-zumbador"),
    
    // --- Símbolos ---
    PARENTESIS_IZQ("("),
    PARENTESIS_DER(")"),
    LLAVE_IZQ("{"),
    LLAVE_DER("}"),
    PUNTO_Y_COMA(";"),
    
    // --- Tokens con valor ---
    NUMERO(),  // Para literales numéricos "repetir 5 veces"
    
    // --- Tokens especiales ---
    ERROR(),   // Para manejar caracteres no válidos
    EOF();     // Fin de archivo

    private final String texto;

    // Constructor para tokens con texto fijo (ej: palabras reservadas)
    Tokens(String texto) {
        this.texto = texto;
    }

    // Constructor para tokens variables (ej: números, errores)
    Tokens() {
        this.texto = null;
    }

    /**
     * Obtiene el texto asociado al token (para tokens fijos).
     */
    public String getTexto() {
        return texto;
    }

    /**
     * Representación legible del token (para depuración).
     */
    @Override
    public String toString() {
        return name() + (texto != null ? " (" + texto + ")" : "");
    }
}