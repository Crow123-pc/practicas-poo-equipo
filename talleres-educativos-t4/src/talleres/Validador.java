package talleres;

import java.time.LocalDateTime;
import java.util.Locale;

/** Todas las reglas de formato y rango están reunidas aquí. */
public final class Validador {
    private Validador() { }

    public static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException(campo + " obligatorio");
        String limpio = valor.strip();
        if (limpio.length() > maximo || limpio.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException(campo + " inválido o demasiado largo");
        return limpio;
    }

    public static String codigo(String valor) {
        String limpio = texto(valor, "Código", 20).toUpperCase(Locale.ROOT);
        if (!limpio.matches("[A-Z0-9][A-Z0-9_-]{0,19}"))
            throw new IllegalArgumentException("Código: use letras, números, guion o guion bajo");
        return limpio;
    }

    public static String dni(String valor) {
        String limpio = texto(valor, "DNI", 8);
        if (!limpio.matches("[0-9]{8}"))
            throw new IllegalArgumentException("DNI: ingrese exactamente 8 dígitos");
        return limpio;
    }

    public static String nombre(String valor, String campo) {
        String limpio = texto(valor, campo, 100);
        if (!limpio.matches("[\\p{L}][\\p{L} .'-]*"))
            throw new IllegalArgumentException(campo + ": use letras y espacios");
        return limpio;
    }

    /** Dato opcional: nueve dígitos; se admite +51, espacios y guiones al ingresarlo. */
    public static String telefono(String valor) {
        if (valor == null || valor.isBlank()) return "";
        String limpio = valor.strip().replace(" ", "").replace("-", "");
        if (limpio.startsWith("+51")) limpio = limpio.substring(3);
        if (!limpio.matches("[0-9]{9}"))
            throw new IllegalArgumentException("Teléfono: ingrese 9 dígitos o deje el campo vacío. Se admite el prefijo +51");
        return limpio;
    }

    public static int edad(int valor) {
        if (valor < 1 || valor > 120) throw new IllegalArgumentException("Edad fuera de rango (1 a 120)");
        return valor;
    }

    public static int cupo(int valor) {
        if (valor < 1 || valor > 10000) throw new IllegalArgumentException("Cupo fuera de rango (1 a 10000)");
        return valor;
    }

    public static int nota(int valor) {
        if (valor < 0 || valor > 20) throw new IllegalArgumentException("Nota fuera de rango (0 a 20)");
        return valor;
    }

    public static void horario(LocalDateTime inicio, LocalDateTime fin) {
        if (inicio == null || fin == null || !inicio.isBefore(fin))
            throw new IllegalArgumentException("El inicio debe ser anterior al fin del taller");
    }
}
