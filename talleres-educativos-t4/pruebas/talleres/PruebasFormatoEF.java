package talleres;

import javax.swing.JTextField;

/** Comprueba fechas reales: un analizador permisivo puede aceptar el 30 de febrero. */
public final class PruebasFormatoEF {
    private static int total;
    private static void rechaza(String texto) {
        try { ComponentesUI.fechaHora(new JTextField(texto)); }
        catch (IllegalArgumentException esperado) { total++; return; }
        throw new AssertionError("Se aceptó fecha imposible: " + texto);
    }
    public static void main(String[] args) {
        rechaza("2026-02-30 09:00");
        rechaza("2026-02-29 09:00");
        rechaza("2026-12-01 24:00");
        rechaza("2026-13-01 09:00");
        if (ComponentesUI.fechaHora(new JTextField("2028-02-29 09:00")).getDayOfMonth()!=29)
            throw new AssertionError("Día bisiesto válido rechazado");
        total++;
        System.out.println("RESULTADO: " + total + " fechas reales y límites conformes.");
    }
}
