package cl.motorsur.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Conexion {
    private static final String URL = System.getenv().getOrDefault("MOTORSUR_DB_URL",
            "jdbc:mysql://localhost:3306/motorsur?useSSL=false&allowPublicKeyRetrieval=true"
            + "&serverTimezone=UTC&characterEncoding=UTF-8");
    private static final String USUARIO = System.getenv().getOrDefault("MOTORSUR_DB_USER", "root");
    private static final String CLAVE = System.getenv().getOrDefault("MOTORSUR_DB_PASS", "");

    private static final String[] SCHEMA = {
        """
        CREATE TABLE IF NOT EXISTS propietarios (
            rut VARCHAR(12) PRIMARY KEY,
            nombre VARCHAR(100) NOT NULL,
            telefono VARCHAR(9) NOT NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS vehiculos (
            patente VARCHAR(6) PRIMARY KEY,
            tipo VARCHAR(20) NOT NULL,
            marca VARCHAR(50) NOT NULL,
            modelo VARCHAR(50) NOT NULL,
            anio INT NOT NULL,
            kilometraje INT NOT NULL,
            estado VARCHAR(20) NOT NULL,
            rut VARCHAR(12) NOT NULL,
            puertas INT NULL,
            combustible VARCHAR(20) NULL,
            cilindrada INT NULL,
            tipo_uso VARCHAR(20) NULL,
            capacidad DOUBLE NULL,
            ejes INT NULL,
            CONSTRAINT fk_vehiculo_propietario FOREIGN KEY (rut) REFERENCES propietarios(rut)
        )
        """
    };

    private Conexion() {}

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void inicializar() throws SQLException {
        try (Connection c = obtener(); Statement st = c.createStatement()) {
            for (String sql : SCHEMA) st.execute(sql);
        }
    }
}