package cl.duoc.tiotec.usuarios.dto;

/** Reglas de validación compartidas por varios DTO (las mismas que usa la app). */
public final class Reglas {

    private Reglas() {
    }

    // Al menos 8 caracteres, con una letra y un número
    public static final String CLAVE = "^(?=.*[A-Za-zÁÉÍÓÚáéíóúÑñ])(?=.*\\d).{8,}$";
    public static final String MENSAJE_CLAVE = "La contraseña debe tener al menos 8 caracteres, una letra y un número";

    public static final String NIVEL = "Básico|Intermedio|Avanzado";
    public static final String MENSAJE_NIVEL = "Nivel no válido";

    // Solo letras y espacios, acepta tildes y ñ
    public static final String NOMBRE = "^[\\p{L} ]+$";
    public static final String MENSAJE_NOMBRE = "El nombre solo puede tener letras y espacios";
}
