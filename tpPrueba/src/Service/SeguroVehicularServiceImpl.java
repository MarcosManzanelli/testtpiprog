/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Service;

import DAO.SeguroVehicularDAO;
import Entities.SeguroVehicular;
import java.time.LocalDate;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * Servicio de negocio para la entidad SeguroVehicular.
 * Mejora: maneja excepciones específicas de la capa de servicio
 * y valida vencimiento (no aceptar fechas pasadas).
 */

/**
 * Servicio de negocio para la entidad SeguroVehicular.
 * Aplica validaciones antes de interactuar con el DAO.
 *
 * Responsabilidades:
 * - Validar aseguradora, póliza, cobertura y vencimiento
 * - Verificar que un vehículo NO tenga dos seguros (RN-05)
 * - Delegar operaciones al DAO
 * - Transformar errores técnicos en mensajes de negocio
 */
public class SeguroVehicularServiceImpl implements GenericService<SeguroVehicular> {

    private final SeguroVehicularDAO seguroDAO;

    public SeguroVehicularServiceImpl(SeguroVehicularDAO seguroDAO) {
        if (seguroDAO == null) {
            throw new IllegalArgumentException("SeguroVehicularDAO no puede ser null");
        }
        this.seguroDAO = seguroDAO;
    }

    // ============================================================
    // INSERTAR
    // ============================================================

    @Override
    public void insertar(SeguroVehicular s) throws ServiceException {
        try {
            validateSeguro(s);

            // RN-05: un vehículo no puede tener dos seguros
            SeguroVehicular existente = seguroDAO.getByVehiculoId(s.getIdVehiculo());
            if (existente != null) {
                throw new ServiceException("El vehículo con ID " + s.getIdVehiculo() + " ya tiene un seguro asociado.");
            }

            try {
                seguroDAO.insertar(s);
            } catch (SQLIntegrityConstraintViolationException ex) {
                // Si la BD tiene UNIQUE(idVehiculo), capturamos la violación y la traducimos
                throw new ServiceException("El vehículo con ID " + s.getIdVehiculo() + " ya tiene un seguro (constraint violation).", ex);
            }

        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("Error al insertar seguro", e);
        }
    }

    // ============================================================
    // ACTUALIZAR
    // ============================================================

    @Override
    public void actualizar(SeguroVehicular s) throws ServiceException {
        try {
            validateSeguro(s);

            if (s.getId() <= 0) {
                throw new IllegalArgumentException("El ID del seguro debe ser mayor a 0 para actualizar.");
            }

            seguroDAO.actualizar(s);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (Exception e) {
            throw new ServiceException("Error al actualizar seguro", e);
        }
    }

    // ============================================================
    // ELIMINAR (soft delete)
    // ============================================================

    @Override
    public void eliminar(int id) throws ServiceException {
        try {
            if (id <= 0) {
                throw new IllegalArgumentException("El ID debe ser mayor a 0.");
            }

            seguroDAO.eliminar(id);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (Exception e) {
            throw new ServiceException("Error al eliminar seguro", e);
        }
    }

    // ============================================================
    // GET BY ID
    // ============================================================

    @Override
    public SeguroVehicular getById(int id) throws ServiceException {
        try {
            if (id <= 0) {
                throw new IllegalArgumentException("El ID debe ser mayor a 0.");
            }
            return seguroDAO.getById(id);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        } catch (Exception e) {
            throw new ServiceException("Error al obtener seguro por ID", e);
        }
    }

    // ============================================================
    // GET ALL
    // ============================================================

    @Override
    public List<SeguroVehicular> getAll() throws ServiceException {
        try {
            return seguroDAO.getAll();
        } catch (Exception e) {
            throw new ServiceException("Error al listar seguros", e);
        }
    }

    // ============================================================
    // VALIDACIONES
    // ============================================================

    private void validateSeguro(SeguroVehicular s) {
        if (s == null) {
            throw new IllegalArgumentException("El seguro no puede ser null.");
        }

        if (s.getAseguradora() == null || s.getAseguradora().trim().isEmpty()) {
            throw new IllegalArgumentException("La aseguradora es obligatoria.");
        }

        if (s.getNroPoliza() == null || s.getNroPoliza().trim().isEmpty()) {
            throw new IllegalArgumentException("El número de póliza es obligatorio.");
        }

        if (s.getCobertura() == null) {
            throw new IllegalArgumentException("La cobertura es obligatoria.");
        }

        if (s.getVencimiento() == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria.");
        }

        // Validación: vencimiento no puede ser en el pasado
        if (s.getVencimiento().isBefore(LocalDate.now().plusDays(1))) {
            throw new IllegalArgumentException("La fecha de vencimiento debe ser futura.");
        }

        if (s.getIdVehiculo() <= 0) {
            throw new IllegalArgumentException("Debe indicar un ID de vehículo válido para asociar el seguro.");
        }
    }
}
