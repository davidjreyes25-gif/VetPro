package cl.vetpro.dao;

import cl.vetpro.db.ConexionBD;
import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.modelo.Tutor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TutorDAOImpl implements TutorDAO {
    private static final String SQL_INSERTAR =
            "INSERT INTO tutor (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_BUSCAR =
            "SELECT rut, nombre_completo, telefono FROM tutor WHERE rut = ?";
    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono FROM tutor ORDER BY nombre_completo";

    @Override
    public void insertar(Tutor tutor) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, tutor.getRut());
            ps.setString(2, tutor.getNombreCompleto());
            ps.setString(3, tutor.getTelefono());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el tutor.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el tutor.", e);
        }
    }

    @Override
    public Tutor buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el tutor.", e);
        }
    }

    @Override
    public boolean existeRut(String rut) throws PersistenciaException {
        return buscarPorRut(rut) != null;
    }

    @Override
    public List<Tutor> listarTodos() throws PersistenciaException {
        List<Tutor> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los tutores.", e);
        }
        return lista;
    }

    private Tutor mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            return new Tutor(rs.getString("rut"), rs.getString("nombre_completo"),
                    rs.getString("telefono"));
        } catch (ValidacionException e) {
            throw new PersistenciaException("Dato inválido almacenado en la base: "
                    + e.getMessage(), e);
        }
    }
}
