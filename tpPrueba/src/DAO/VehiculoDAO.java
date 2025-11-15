package DAO;

import Entities.Vehiculo;
import config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Vehiculo.
 * Gestiona todas las operaciones de persistencia de vehículos en la base de datos.
 *
 * Características:
 * - Implementa GenericDAO<Vehiculo> para operaciones CRUD estándar.
 * - Usa PreparedStatements en TODAS las consultas (protección contra SQL injection).
 * - Implementa soft delete mediante la columna eliminado (heredada de Base).
 * - NO carga el seguro asociado (la relación 1..1 se gestiona desde SeguroVehicularDAO).
 *
 * Patrón: DAO con try-with-resources para manejo automático de recursos JDBC.
 */
public class VehiculoDAO implements GenericDAO<Vehiculo> {

    // ==============================
    //           QUERIES SQL
    // ==============================

    /**
     * Inserta un vehículo con dominio, marca, modelo, año y nroChasis.
     * El id es AUTO_INCREMENT y se obtiene con RETURN_GENERATED_KEYS.
     * El campo eliminado tiene DEFAULT FALSE en la BD.
     */
    private static final String INSERT_SQL =
            "INSERT INTO vehiculo (dominio, marca, modelo, anio, nroChasis) VALUES (?, ?, ?, ?, ?)";

    /**
     * Actualiza los datos básicos del vehículo por id.
     * No modifica el flag eliminado.
     */
    private static final String UPDATE_SQL =
            "UPDATE vehiculo SET dominio = ?, marca = ?, modelo = ?, anio = ?, nroChasis = ? WHERE id = ?";

    /**
     * Soft delete: marca eliminado = TRUE sin borrar físicamente la fila.
     */
    private static final String DELETE_SQL =
            "UPDATE vehiculo SET eliminado = TRUE WHERE id = ?";

    /**
     * Obtiene un vehículo por ID, solo si está activo (eliminado = FALSE).
     */
    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM vehiculo WHERE id = ? AND eliminado = FALSE";

    /**
     * Obtiene todos los vehículos activos (eliminado = FALSE).
     */
    private static final String SELECT_ALL_SQL =
            "SELECT * FROM vehiculo WHERE eliminado = FALSE";


    // ==============================
    //           CRUD
    // ==============================

    /**
     * Inserta un vehículo en la base de datos (versión sin transacción).
     * Asigna el id autogenerado al objeto Vehiculo.
     */
    @Override
    public void insertar(Vehiculo v) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setVehiculoParameters(stmt, v);
            stmt.executeUpdate();
            setGeneratedId(stmt, v);
        }
    }

    /**
     * Inserta un vehículo dentro de una transacción existente.
     * NO crea nueva conexión, recibe una Connection externa.
     * NO cierra la conexión.
     */
    @Override
    public void insertTx(Vehiculo v, Connection conn) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            setVehiculoParameters(stmt, v);
            stmt.executeUpdate();
            setGeneratedId(stmt, v);
        }
    }

    /**
     * Actualiza un vehículo existente en la base de datos.
     *
     * @param v Vehiculo con los datos actualizados (id debe ser > 0)
     * @throws SQLException si el vehículo no existe o hay error de BD
     */
    @Override
    public void actualizar(Vehiculo v) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, v.getDominio());
            stmt.setString(2, v.getMarca());
            stmt.setString(3, v.getModelo());
            stmt.setInt(4, v.getAnio());
            stmt.setString(5, v.getNroChasis());
            stmt.setLong(6, v.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No se pudo actualizar el vehículo con ID: " + v.getId());
            }
        }
    }

    /**
     * Elimina lógicamente un vehículo (soft delete).
     * Marca eliminado = TRUE sin borrar físicamente la fila.
     *
     * @param id ID del vehículo a eliminar
     * @throws SQLException si el vehículo no existe o ya está eliminado
     */
    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("No se encontró vehículo con ID: " + id);
            }
        }
    }

    /**
     * Obtiene un vehículo por su ID.
     * Solo retorna vehículos activos (eliminado = FALSE).
     *
     * @param id ID del vehículo a buscar
     * @return Vehiculo encontrado, o null si no existe o está eliminado
     * @throws SQLException si hay error de BD
     */
    @Override
    public Vehiculo getById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToVehiculo(rs);
                }
            }
        }
        return null;
    }

    /**
     * Obtiene todos los vehículos activos (eliminado = FALSE).
     *
     * @return Lista de vehículos activos (puede estar vacía)
     * @throws SQLException si hay error de BD
     */
    @Override
    public List<Vehiculo> getAll() throws SQLException {
        List<Vehiculo> vehiculos = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                vehiculos.add(mapResultSetToVehiculo(rs));
            }
        }

        return vehiculos;
    }


    // ==============================
    //        MÉTODOS AUXILIARES
    // ==============================

    /**
     * Setea los parámetros básicos de Vehiculo en un PreparedStatement.
     * Usado por insertar() e insertTx().
     */
    private void setVehiculoParameters(PreparedStatement stmt, Vehiculo v) throws SQLException {
        stmt.setString(1, v.getDominio());
        stmt.setString(2, v.getMarca());
        stmt.setString(3, v.getModelo());
        stmt.setInt(4, v.getAnio());
        stmt.setString(5, v.getNroChasis());
    }

    /**
     * Obtiene el ID autogenerado por la BD después de un INSERT
     * y lo asigna al objeto Vehiculo.
     */
    private void setGeneratedId(PreparedStatement stmt, Vehiculo v) throws SQLException {
        try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                v.setId(generatedKeys.getLong(1));
            } else {
                throw new SQLException("La inserción del vehículo falló, no se obtuvo ID generado");
            }
        }
    }

    /**
     * Mapea un ResultSet a un objeto Vehiculo.
     * Reconstruye el objeto usando setters.
     *
     * Mapeo de columnas:
     * - id
     * - eliminado
     * - dominio
     * - marca
     * - modelo
     * - anio
     * - nroChasis
     *
     * @param rs ResultSet posicionado en una fila con datos de vehículo
     * @return Vehiculo reconstruido
     * @throws SQLException si hay error al leer columnas
     */
    private Vehiculo mapResultSetToVehiculo(ResultSet rs) throws SQLException {
        Vehiculo v = new Vehiculo();
        v.setId(rs.getLong("id"));
        v.setEliminado(rs.getBoolean("eliminado"));
        v.setDominio(rs.getString("dominio"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnio(rs.getInt("anio"));
        v.setNroChasis(rs.getString("nroChasis"));
        return v;
    }
}
