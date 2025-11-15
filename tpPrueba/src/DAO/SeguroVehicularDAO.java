package DAO;

import Entities.SeguroVehicular;
import Entities.Cobertura;
import config.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad SeguroVehicular.
 * Gestiona todas las operaciones de persistencia de seguros en la base de datos.
 *
 * Características:
 * - Implementa GenericDAO<SeguroVehicular> para operaciones CRUD estándar.
 * - Usa PreparedStatements en TODAS las consultas (protección SQL injection).
 * - Implementa soft delete (eliminado=TRUE).
 * - Gestiona relación 1→1 con Vehiculo mediante la FK idVehiculo.
 *
 * Patrón: DAO con try-with-resources para manejo automatic de recursos JDBC.
 */
public class SeguroVehicularDAO implements GenericDAO<SeguroVehicular> {

    // ============================================================
    //                        QUERIES SQL
    // ============================================================

    private static final String INSERT_SQL =
            "INSERT INTO segurovehicular (aseguradora, nroPoliza, cobertura, vencimiento, idVehiculo) " +
            "VALUES (?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE segurovehicular SET aseguradora = ?, nroPoliza = ?, cobertura = ?, vencimiento = ? " +
            "WHERE id = ?";

    private static final String DELETE_SQL =
            "UPDATE segurovehicular SET eliminado = TRUE WHERE id = ?";

    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM segurovehicular WHERE id = ? AND eliminado = FALSE";

    private static final String SELECT_BY_VEHICULO_SQL =
            "SELECT * FROM segurovehicular WHERE idVehiculo = ? AND eliminado = FALSE";

    private static final String SELECT_ALL_SQL =
            "SELECT * FROM segurovehicular WHERE eliminado = FALSE";


    // ============================================================
    //                          INSERTAR
    // ============================================================

    @Override
    public void insertar(SeguroVehicular s) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setSeguroParameters(stmt, s);
            stmt.executeUpdate();

            setGeneratedId(stmt, s);
        }
    }

    /**
     * Inserta dentro de una transacción externa.
     */
    @Override
    public void insertTx(SeguroVehicular s, Connection conn) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setSeguroParameters(stmt, s);
            stmt.executeUpdate();
            setGeneratedId(stmt, s);
        }
    }


    // ============================================================
    //                          ACTUALIZAR
    // ============================================================

    @Override
    public void actualizar(SeguroVehicular s) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, s.getAseguradora());
            stmt.setString(2, s.getNroPoliza());
            stmt.setString(3, s.getCobertura().name());
            stmt.setDate(4, Date.valueOf(s.getVencimiento()));
            stmt.setLong(5, s.getId());

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("No se pudo actualizar el seguro con ID: " + s.getId());
            }
        }
    }


    // ============================================================
    //                           ELIMINAR (soft delete)
    // ============================================================

    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setLong(1, id);
            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("No se encontró seguro con ID: " + id);
            }
        }
    }


    // ============================================================
    //                           OBTENER POR ID
    // ============================================================

    @Override
    public SeguroVehicular getById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSeguro(rs);
                }
            }
        }
        return null;
    }

    /**
     * Obtiene un seguro por ID de vehículo (relación 1 a 1)
     */
    public SeguroVehicular getByVehiculoId(long idVehiculo) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_VEHICULO_SQL)) {

            stmt.setLong(1, idVehiculo);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSeguro(rs);
                }
            }
        }
        return null;
    }


    // ============================================================
    //                           LISTAR TODOS
    // ============================================================

    @Override
    public List<SeguroVehicular> getAll() throws SQLException {
        List<SeguroVehicular> lista = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapResultSetToSeguro(rs));
            }
        }
        return lista;
    }


    // ============================================================
    //                    MÉTODOS AUXILIARES
    // ============================================================

    private void setSeguroParameters(PreparedStatement stmt, SeguroVehicular s) throws SQLException {
        stmt.setString(1, s.getAseguradora());
        stmt.setString(2, s.getNroPoliza());
        stmt.setString(3, s.getCobertura().name());         // enum → String
        stmt.setDate(4, Date.valueOf(s.getVencimiento()));  // LocalDate → java.sql.Date
        stmt.setLong(5, s.getIdVehiculo());                 // FK hacia vehiculo
    }

    private void setGeneratedId(PreparedStatement stmt, SeguroVehicular s) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                s.setId(keys.getLong(1));
            } else {
                throw new SQLException("No se obtuvo ID generado para seguro.");
            }
        }
    }

    private SeguroVehicular mapResultSetToSeguro(ResultSet rs) throws SQLException {
        SeguroVehicular s = new SeguroVehicular();

        s.setId(rs.getLong("id"));
        s.setEliminado(rs.getBoolean("eliminado"));
        s.setAseguradora(rs.getString("aseguradora"));
        s.setNroPoliza(rs.getString("nroPoliza"));
        s.setCobertura(Cobertura.valueOf(rs.getString("cobertura")));
        s.setVencimiento(rs.getDate("vencimiento").toLocalDate());
        s.setIdVehiculo(rs.getLong("idVehiculo"));

        return s;
    }
}
