package cl.vetpro.dao;

import cl.vetpro.db.ConexionBD;
import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.modelo.Ave;
import cl.vetpro.modelo.Dieta;
import cl.vetpro.modelo.Estado;
import cl.vetpro.modelo.Gato;
import cl.vetpro.modelo.Paciente;
import cl.vetpro.modelo.Pelaje;
import cl.vetpro.modelo.Perro;
import cl.vetpro.modelo.Tamano;
import cl.vetpro.modelo.TipoPaciente;
import cl.vetpro.modelo.Tutor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAOImpl implements PacienteDAO {
    private static final String SQL_SELECT_BASE =
            "SELECT p.codigo, t.nombre AS tipo, p.nombre, p.raza, p.anio_nacimiento, p.peso_kg, "
                    + "e.nombre AS estado, tu.rut, tu.nombre_completo, tu.telefono, "
                    + "pe.tamano, pe.vacunas, g.pelaje, g.esterilizado, "
                    + "a.envergadura_cm, a.dieta "
                    + "FROM paciente p "
                    + "JOIN tipo_paciente t ON t.id_tipo = p.id_tipo "
                    + "JOIN estado e ON e.id_estado = p.id_estado "
                    + "JOIN tutor tu ON tu.rut = p.rut_tutor "
                    + "LEFT JOIN perro pe ON pe.codigo = p.codigo "
                    + "LEFT JOIN gato g ON g.codigo = p.codigo "
                    + "LEFT JOIN ave a ON a.codigo = p.codigo ";

    private static final String SQL_LISTAR = SQL_SELECT_BASE + "ORDER BY p.codigo";
    private static final String SQL_BUSCAR = SQL_SELECT_BASE + "WHERE p.codigo = ?";

    private static final String SQL_INSERT_PACIENTE =
            "INSERT INTO paciente (codigo, id_tipo, nombre, raza, anio_nacimiento, peso_kg, "
                    + "id_estado, rut_tutor) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_PERRO =
            "INSERT INTO perro (codigo, tamano, vacunas) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_GATO =
            "INSERT INTO gato (codigo, pelaje, esterilizado) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_AVE =
            "INSERT INTO ave (codigo, envergadura_cm, dieta) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_PACIENTE =
            "UPDATE paciente SET nombre = ?, raza = ?, anio_nacimiento = ?, peso_kg = ?, "
                    + "id_estado = ?, rut_tutor = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_PERRO =
            "UPDATE perro SET tamano = ?, vacunas = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_GATO =
            "UPDATE gato SET pelaje = ?, esterilizado = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_AVE =
            "UPDATE ave SET envergadura_cm = ?, dieta = ? WHERE codigo = ?";

    private static final String SQL_DELETE = "DELETE FROM paciente WHERE codigo = ?";
    private static final String SQL_EXISTE = "SELECT 1 FROM paciente WHERE codigo = ?";
    private static final String SQL_CONTAR =
            "SELECT COUNT(*) FROM paciente WHERE id_tipo = ? AND id_estado <> ?";

    @Override
    public void insertar(Paciente p) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_PACIENTE)) {
                ps.setString(1, p.getCodigo());
                ps.setInt(2, idTipo(p.getTipo()));
                ps.setString(3, p.getNombre());
                ps.setString(4, p.getRaza());
                ps.setInt(5, p.getAnioNacimiento());
                ps.setDouble(6, p.getPesoKg());
                ps.setInt(7, idEstado(p.getEstado()));
                ps.setString(8, p.getTutor().getRut());
                verificarUnaFila(ps.executeUpdate(), "registrar el paciente");
            }
            escribirEspecie(con, p, true);
            con.commit();
        } catch (SQLException e) {
            deshacer(con);
            throw new PersistenciaException("Error al insertar el paciente.", e);
        } catch (PersistenciaException e) {
            deshacer(con);
            throw e;
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public boolean actualizar(Paciente p) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);

            int filas;
            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_PACIENTE)) {
                ps.setString(1, p.getNombre());
                ps.setString(2, p.getRaza());
                ps.setInt(3, p.getAnioNacimiento());
                ps.setDouble(4, p.getPesoKg());
                ps.setInt(5, idEstado(p.getEstado()));
                ps.setString(6, p.getTutor().getRut());
                ps.setString(7, p.getCodigo());
                filas = ps.executeUpdate();
            }
            escribirEspecie(con, p, false);
            con.commit();
            return filas == 1;
        } catch (SQLException e) {
            deshacer(con);
            throw new PersistenciaException("Error al actualizar el paciente.", e);
        } catch (PersistenciaException e) {
            deshacer(con);
            throw e;
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    private void escribirEspecie(Connection con, Paciente p, boolean insertar)
            throws SQLException, PersistenciaException {
        switch (p.getTipo()) {
            case PERRO -> {
                Perro x = (Perro) p;
                try (PreparedStatement ps = con.prepareStatement(
                        insertar ? SQL_INSERT_PERRO : SQL_UPDATE_PERRO)) {
                    if (insertar) {
                        ps.setString(1, x.getCodigo());
                        ps.setString(2, x.getTamano().getEtiqueta());
                        ps.setInt(3, x.getVacunas());
                    } else {
                        ps.setString(1, x.getTamano().getEtiqueta());
                        ps.setInt(2, x.getVacunas());
                        ps.setString(3, x.getCodigo());
                    }
                    verificarUnaFila(ps.executeUpdate(), "guardar los datos del perro");
                }
            }
            case GATO -> {
                Gato x = (Gato) p;
                try (PreparedStatement ps = con.prepareStatement(
                        insertar ? SQL_INSERT_GATO : SQL_UPDATE_GATO)) {
                    if (insertar) {
                        ps.setString(1, x.getCodigo());
                        ps.setString(2, x.getPelaje().getEtiqueta());
                        ps.setBoolean(3, x.isEsterilizado());
                    } else {
                        ps.setString(1, x.getPelaje().getEtiqueta());
                        ps.setBoolean(2, x.isEsterilizado());
                        ps.setString(3, x.getCodigo());
                    }
                    verificarUnaFila(ps.executeUpdate(), "guardar los datos del gato");
                }
            }
            case AVE -> {
                Ave x = (Ave) p;
                try (PreparedStatement ps = con.prepareStatement(
                        insertar ? SQL_INSERT_AVE : SQL_UPDATE_AVE)) {
                    if (insertar) {
                        ps.setString(1, x.getCodigo());
                        ps.setDouble(2, x.getEnvergaduraCm());
                        ps.setString(3, x.getDieta().getEtiqueta());
                    } else {
                        ps.setDouble(1, x.getEnvergaduraCm());
                        ps.setString(2, x.getDieta().getEtiqueta());
                        ps.setString(3, x.getCodigo());
                    }
                    verificarUnaFila(ps.executeUpdate(), "guardar los datos del ave");
                }
            }
            default -> throw new PersistenciaException("Tipo de paciente no soportado.");
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el paciente.", e);
        }
    }

    @Override
    public Paciente buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el paciente.", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar el código de ficha.", e);
        }
    }

    @Override
    public List<Paciente> listarTodos() throws PersistenciaException {
        List<Paciente> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pacientes.", e);
        }
        return lista;
    }

    @Override
    public int contarSinAltaPorTipo(TipoPaciente tipo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR)) {
            ps.setInt(1, idTipo(tipo));
            ps.setInt(2, idEstado(Estado.DADO_DE_ALTA));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar los pacientes de la especie.", e);
        }
    }

    private Paciente mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            Tutor tutor = new Tutor(rs.getString("rut"),
                    rs.getString("nombre_completo"), rs.getString("telefono"));
            TipoPaciente tipo = TipoPaciente.desdeEtiqueta(rs.getString("tipo"));
            Estado estado = Estado.desdeEtiqueta(rs.getString("estado"));
            String codigo = rs.getString("codigo");
            String nombre = rs.getString("nombre");
            String raza = rs.getString("raza");
            int anio = rs.getInt("anio_nacimiento");
            double peso = rs.getDouble("peso_kg");

            return switch (tipo) {
                case PERRO -> new Perro(codigo, nombre, raza, anio, peso, estado, tutor,
                        Tamano.desdeEtiqueta(rs.getString("tamano")), rs.getInt("vacunas"));
                case GATO -> new Gato(codigo, nombre, raza, anio, peso, estado, tutor,
                        Pelaje.desdeEtiqueta(rs.getString("pelaje")),
                        rs.getBoolean("esterilizado"));
                case AVE -> new Ave(codigo, nombre, raza, anio, peso, estado, tutor,
                        rs.getDouble("envergadura_cm"),
                        Dieta.desdeEtiqueta(rs.getString("dieta")));
            };
        } catch (ValidacionException | IllegalArgumentException e) {
            throw new PersistenciaException("Dato inválido almacenado en la base: "
                    + e.getMessage(), e);
        }
    }

    private int idTipo(TipoPaciente tipo) {
        return tipo.ordinal() + 1;
    }

    private int idEstado(Estado estado) {
        return estado.ordinal() + 1;
    }

    private void verificarUnaFila(int filas, String accion) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se pudo " + accion + " (filas afectadas: "
                    + filas + ").");
        }
    }

    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                System.err.println("Error al deshacer la transacción: " + ex.getMessage());
            }
        }
    }
}
