package utilidades;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Validaciones {
    /** Devuelve el campo limpio o identifica el dato que falta. */
    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank())
            throw new IllegalArgumentException("Completa el campo " + campo + ".");
        return valor.strip();
    }

    /** Acepta coma o punto decimal y hasta dos cifras de céntimos. */
    public static double precio(String entrada) {
        String valor = texto(entrada, "precio").replace(',', '.');
        if (!valor.matches("[0-9]+(\\.[0-9]{1,2})?"))
            throw new IllegalArgumentException("Precio inválido. Ejemplo válido: 12,50");
        return validarPrecio(Double.parseDouble(valor));
    }

    /** Protege también las altas realizadas directamente desde Java. */
    public static double validarPrecio(double valor) {
        if (!Double.isFinite(valor) || valor <= 0 || valor >= 1_000_000_000
                || java.math.BigDecimal.valueOf(valor).stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("El precio debe estar entre 0,01 y 999999999,99 con hasta dos decimales.");
        return valor;
    }

    /** Convierte el stock sin aceptar fracciones ni desbordamientos. */
    public static int cantidad(String entrada) {
        try {
            int valor = Integer.parseInt(texto(entrada, "cantidad"));
            if (valor >= 0) return valor;
        } catch (NumberFormatException ignorada) {
            // El mismo aviso sirve para texto y números fuera de rango.
        }
        throw new IllegalArgumentException("Indica una cantidad entera entre 0 y 2147483647.");
    }

    /** LocalDate rechaza días inexistentes, incluso en febrero. */
    public static LocalDate fecha(String entrada) {
        String valor = texto(entrada, "vencimiento");
        try {
            if (valor.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") && !valor.startsWith("0000"))
                return LocalDate.parse(valor);
        } catch (DateTimeParseException ignorada) {
            // Se muestra el formato esperado en español.
        }
        throw new IllegalArgumentException("Usa una fecha válida en formato AAAA-MM-DD.");
    }
}
