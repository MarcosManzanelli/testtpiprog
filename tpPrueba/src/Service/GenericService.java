/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Service;

import java.util.List;

/**
 * Interfaz genérica para la capa de servicios.
 * Reemplaza el uso de "throws Exception" por la excepción de servicio específica.
 */
public interface GenericService<T> {
    void insertar(T entidad) throws ServiceException;
    void actualizar(T entidad) throws ServiceException;
    void eliminar(int id) throws ServiceException;
    T getById(int id) throws ServiceException;
    List<T> getAll() throws ServiceException;
}

