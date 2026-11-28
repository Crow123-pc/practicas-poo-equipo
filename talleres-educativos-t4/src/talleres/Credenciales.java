package talleres;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Contraseña local elegida en el primer uso; se guarda una derivación con sal, no la clave. */
public final class Credenciales {
    private static final int ITERACIONES = 120_000;
    private final Path archivo;

    public Credenciales(Path archivo) { this.archivo = archivo.toAbsolutePath().normalize(); }
    public boolean configuradas() { return Files.exists(archivo); }

    public void crear(char[] clave, char[] confirmacion) throws IOException {
        if (configuradas()) throw new IllegalStateException("La contraseña ya está configurada");
        if (clave.length < 8) throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        if (!Arrays.equals(clave, confirmacion))
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        byte[] resumen = derivar(clave, sal);
        Files.createDirectories(archivo.getParent());
        Path temporal = Files.createTempFile(archivo.getParent(), "acceso-", ".tmp");
        try {
            Files.write(temporal, List.of("PBKDF2-SHA256", Base64.getEncoder().encodeToString(sal),
                    Base64.getEncoder().encodeToString(resumen)), StandardCharsets.UTF_8);
            try { Files.move(temporal, archivo, StandardCopyOption.ATOMIC_MOVE); }
            catch (java.nio.file.AtomicMoveNotSupportedException error) {
                Files.move(temporal, archivo);
            }
        } finally { Files.deleteIfExists(temporal); }
    }

    public boolean verificar(char[] clave) throws IOException {
        if (!configuradas()) return false;
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        if (lineas.size() != 3 || !"PBKDF2-SHA256".equals(lineas.get(0)))
            throw new IOException("Archivo de acceso inválido");
        try {
            byte[] sal = Base64.getDecoder().decode(lineas.get(1));
            byte[] esperado = Base64.getDecoder().decode(lineas.get(2));
            return MessageDigest.isEqual(esperado, derivar(clave, sal));
        } catch (IllegalArgumentException error) {
            throw new IOException("Archivo de acceso inválido", error);
        }
    }

    private static byte[] derivar(char[] clave, byte[] sal) {
        PBEKeySpec especificacion = new PBEKeySpec(clave, sal, ITERACIONES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
        } catch (Exception error) {
            throw new IllegalStateException("No se pudo procesar la contraseña", error);
        } finally { especificacion.clearPassword(); }
    }
}
