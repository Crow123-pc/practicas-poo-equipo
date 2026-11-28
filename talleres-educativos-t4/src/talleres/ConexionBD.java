package talleres;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Una conexión JDBC local por operación; H2 no necesita servidor ni Internet. */
public final class ConexionBD {
    private final Path base;
    public ConexionBD(Path base) {
        this.base = base.toAbsolutePath().normalize();
        if (this.base.toString().contains(";")) throw new IllegalArgumentException("La ruta de la base no puede contener punto y coma");
    }
    public Path archivo() { return base; }
    public String url() { return "jdbc:h2:file:" + base + ";DB_CLOSE_ON_EXIT=FALSE;LOCK_TIMEOUT=5000"; }
    public Connection abrir() throws SQLException, IOException {
        Files.createDirectories(base.getParent());
        return DriverManager.getConnection(url(), "sa", "");
    }
}
