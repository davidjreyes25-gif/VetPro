package cl.vetpro.db;

import cl.vetpro.excepcion.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static final String URL =
            "jdbc:mysql://localhost:3306/vetpro?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=America/Santiago&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar con la base de datos MySQL. "
                    + "Verifique que el servidor esté encendido y que exista la base 'vetpro'.", e);
        }
    }

    public static void cerrar(AutoCloseable recurso) {
        if (recurso != null) {
            try {
                recurso.close();
            } catch (Exception e) {
                System.err.println("Error al cerrar recurso: " + e.getMessage());
            }
        }
    }
}
