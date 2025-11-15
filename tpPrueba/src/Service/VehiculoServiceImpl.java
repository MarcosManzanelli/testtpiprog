/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Service;
/**
 * Implementación del servicio de negocio para la entidad Vehiculo.
 * Aplica validaciones antes de delegar en el DAO.
 * - Implementa GenericService<Vehiculo>
 * - Recibe un GenericDAO<Vehiculo> por constructor (inyección de dependencias)
 */

import DAO.GenericDAO;
import Entities.Vehiculo;
import java.util.List;

public class VehiculoServiceImpl implements GenericService<Vehiculo> {

   /**
     * DAO genérico para acceso a datos de Vehiculo.
     * Normalmente será una instancia de VehiculoDAO.
     */
    private final GenericDAO<Vehiculo> vehiculoDAO;

    /**
     * Constructor con inyección de dependencias.
     *
     * @param vehiculoDAO implementación concreta de GenericDAO<Vehiculo>
     *                    (por ejemplo: new VehiculoDAO())
     */
    public VehiculoServiceImpl(GenericDAO<Vehiculo> vehiculoDAO) {
        if (vehiculoDAO == null) {
            throw new IllegalArgumentException("vehiculoDAO no puede ser null");
        }
        this.vehiculoDAO = vehiculoDAO;
    }

    /**
     * Inserta un nuevo vehículo.
     * Valida antes de delegar al DAO.
     */
    @Override
    public void insertar(Vehiculo v) throws ServiceException {
        try {
            validateVehiculo(v);
            vehiculoDAO.insertar(v);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (Exception e) {
            throw new ServiceException("Error al insertar vehículo", e);
        }
    }

    /**
     * Actualiza un vehículo existente.
     * Verifica ID válido y datos correctos.
     */
    @Override
    public void actualizar(Vehiculo v) throws ServiceException {
        try {
            validateVehiculo(v);

            if (v.getId() <= 0) {
                throw new IllegalArgumentException("El ID del vehículo debe ser mayor a 0 para actualizar");
            }

            vehiculoDAO.actualizar(v);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (Exception e) {
            throw new ServiceException("Error al actualizar vehículo", e);
        }
    }

    /**
     * Elimina lógicamente (soft delete) un vehículo.
     */
    @Override
    public void eliminar(int id) throws ServiceException {
        try {
            if (id <= 0) {
                throw new IllegalArgumentException("El ID debe ser mayor a 0");
            }

            vehiculoDAO.eliminar(id);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (Exception e) {
            throw new ServiceException("Error al eliminar vehículo", e);
        }
    }

    /**
     * Obtiene un vehículo por su ID.
     */
    @Override
    public Vehiculo getById(int id) throws ServiceException {
        try {
            if (id <= 0) {
                throw new IllegalArgumentException("El ID debe ser mayor a 0");
            }

            return vehiculoDAO.getById(id);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (Exception e) {
            throw new ServiceException("Error al obtener vehículo por ID", e);
        }
    }

    /**
     * Lista todos los vehículos activos.
     */
    @Override
    public List<Vehiculo> getAll() throws ServiceException {
        try {
            return vehiculoDAO.getAll();
        } catch (Exception e) {
            throw new ServiceException("Error al listar vehículos", e);
        }
    }

    // ================================
    // VALIDACIONES DE NEGOCIO
    // ================================

    /**
     * Valida los datos del vehículo según las reglas de negocio
     * y coherentes con las restricciones de la BD.
     */
    private void validateVehiculo(Vehiculo v) {
        if (v == null) {
            throw new IllegalArgumentException("El vehículo no puede ser null");
        }
        if (v.getDominio() == null || v.getDominio().trim().isEmpty()) {
            throw new IllegalArgumentException("El dominio es obligatorio");
        }
        if (v.getMarca() == null || v.getMarca().trim().isEmpty()) {
            throw new IllegalArgumentException("La marca es obligatoria");
        }
        if (v.getModelo() == null || v.getModelo().trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio");
        }
        if (v.getAnio() < 1990 || v.getAnio() > 2030) { // coherente con CHECK de la BD
            throw new IllegalArgumentException("El año del vehículo debe estar entre 1990 y 2030");
        }
    }

}

