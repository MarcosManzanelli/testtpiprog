/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Main;


import Entities.Cobertura;
import Entities.SeguroVehicular;
import Entities.Vehiculo;
import Service.GenericService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Controlador de operaciones del menú (Menu Handler).
 * Gestiona la interacción con el usuario por consola y delega toda la
 * lógica de negocio a los servicios correspondientes.
 *
 * Responsabilidades:
 * - Capturar entrada del usuario (Scanner)
 * - Validar y formatear inputs
 * - Llamar a servicios para ejecutar las acciones CRUD
 * - Mostrar resultados, mensajes y errores
 *
 * Importante:
 * - No contiene reglas de negocio (esas están en los Services)
 * - No accede directamente a la BD (usa Services → DAO)
 * - Mantiene la aplicación robusta frente a entradas incorrectas
 */
public class MenuHandler {

    private final Scanner scanner;
    private final GenericService<Vehiculo> vehiculoService;
    private final GenericService<SeguroVehicular> seguroService;

    public MenuHandler(Scanner scanner,
                       GenericService<Vehiculo> vehiculoService,
                       GenericService<SeguroVehicular> seguroService) {

        if (scanner == null) throw new IllegalArgumentException("Scanner no puede ser null");
        if (vehiculoService == null) throw new IllegalArgumentException("VehiculoService no puede ser null");
        if (seguroService == null) throw new IllegalArgumentException("SeguroService no puede ser null");

        this.scanner = scanner;
        this.vehiculoService = vehiculoService;
        this.seguroService = seguroService;
    }

    // =========================================================================
    // ======================       VEHÍCULOS       ============================
    // =========================================================================

    /**
     * Opción 1: Crear un vehículo.
     * Pide dominio, marca, modelo, año y opcionalmente número de chasis.
     */
    public void crearVehiculo() {
        try {
            System.out.print("Dominio: ");
            String dominio = scanner.nextLine().trim();

            System.out.print("Marca: ");
            String marca = scanner.nextLine().trim();

            System.out.print("Modelo: ");
            String modelo = scanner.nextLine().trim();

            System.out.print("Año: ");
            int anio = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Número de chasis (Enter para dejar vacío): ");
            String nroChasis = scanner.nextLine().trim();
            if (nroChasis.isEmpty()) nroChasis = null;

            Vehiculo v = new Vehiculo();
            v.setDominio(dominio);
            v.setMarca(marca);
            v.setModelo(modelo);
            v.setAnio(anio);
            v.setNroChasis(nroChasis);

            vehiculoService.insertar(v);
            System.out.println("Vehículo creado con ID: " + v.getId());

        } catch (Exception e) {
            System.err.println("Error al crear vehículo: " + e.getMessage());
        }
    }

    /**
     * Opción 2: Listar todos los vehículos activos.
     */
    public void listarVehiculos() {
        try {
            List<Vehiculo> vehiculos = vehiculoService.getAll();
            if (vehiculos.isEmpty()) {
                System.out.println("No se encontraron vehículos.");
                return;
            }
            vehiculos.forEach(System.out::println);

        } catch (Exception e) {
            System.err.println("Error al listar vehículos: " + e.getMessage());
        }
    }

    /**
     * Opción 3: Actualizar un vehículo existente.
     * Usa el patrón "Enter para mantener valor actual".
     */
    public void actualizarVehiculo() {
        try {
            System.out.print("ID del vehículo a actualizar: ");
            int id = Integer.parseInt(scanner.nextLine());

            Vehiculo v = vehiculoService.getById(id);
            if (v == null) {
                System.out.println("Vehículo no encontrado.");
                return;
            }

            System.out.println("Deje vacío para mantener el valor actual.");

            System.out.print("Nuevo dominio (" + v.getDominio() + "): ");
            String dominio = scanner.nextLine().trim();
            if (!dominio.isEmpty()) v.setDominio(dominio);

            System.out.print("Nueva marca (" + v.getMarca() + "): ");
            String marca = scanner.nextLine().trim();
            if (!marca.isEmpty()) v.setMarca(marca);

            System.out.print("Nuevo modelo (" + v.getModelo() + "): ");
            String modelo = scanner.nextLine().trim();
            if (!modelo.isEmpty()) v.setModelo(modelo);

            System.out.print("Nuevo año (" + v.getAnio() + "): ");
            String anioStr = scanner.nextLine().trim();
            if (!anioStr.isEmpty()) v.setAnio(Integer.parseInt(anioStr));

            System.out.print("Nuevo chasis (" + v.getNroChasis() + "): ");
            String chasis = scanner.nextLine().trim();
            if (!chasis.isEmpty()) v.setNroChasis(chasis);

            vehiculoService.actualizar(v);
            System.out.println("Vehículo actualizado correctamente.");

        } catch (Exception e) {
            System.err.println("Error al actualizar vehículo: " + e.getMessage());
        }
    }

    /**
     * Opción 4: Eliminar un vehículo (soft delete).
     */
    public void eliminarVehiculo() {
        try {
            System.out.print("ID del vehículo a eliminar: ");
            int id = Integer.parseInt(scanner.nextLine());

            vehiculoService.eliminar(id);
            System.out.println("Vehículo eliminado correctamente (soft delete).");

        } catch (Exception e) {
            System.err.println("Error al eliminar vehículo: " + e.getMessage());
        }
    }


    // =========================================================================
    // ======================     SEGUROS VEHICULARES      ====================
    // =========================================================================

    /**
     * Opción 5: Crear seguro y asociarlo a un vehículo.
     * Aplica validaciones del service (RN-05: relación 1:1).
     */
    public void crearSeguro() {
        try {
            System.out.print("ID del vehículo a asegurar: ");
            long idVehiculo = Long.parseLong(scanner.nextLine());

            System.out.print("Aseguradora: ");
            String aseguradora = scanner.nextLine().trim();

            System.out.print("Número de póliza: ");
            String nroPoliza = scanner.nextLine().trim();

            System.out.print("Cobertura (RC, TERCEROS, TODO_RIESGO): ");
            String coberturaStr = scanner.nextLine().trim().toUpperCase();
            Cobertura cobertura = Cobertura.valueOf(coberturaStr);

            System.out.print("Fecha de vencimiento (AAAA-MM-DD): ");
            LocalDate vencimiento = LocalDate.parse(scanner.nextLine().trim());

            SeguroVehicular s = new SeguroVehicular();
            s.setAseguradora(aseguradora);
            s.setNroPoliza(nroPoliza);
            s.setCobertura(cobertura);
            s.setVencimiento(vencimiento);
            s.setIdVehiculo(idVehiculo);

            seguroService.insertar(s);
            System.out.println("Seguro creado con ID: " + s.getId());

        } catch (Exception e) {
            System.err.println("Error al crear seguro: " + e.getMessage());
        }
    }

    /**
     * Opción 6: Listar todos los seguros activos.
     */
    public void listarSeguros() {
        try {
            List<SeguroVehicular> lista = seguroService.getAll();
            if (lista.isEmpty()) {
                System.out.println("No hay seguros registrados.");
                return;
            }
            lista.forEach(System.out::println);

        } catch (Exception e) {
            System.err.println("Error al listar seguros: " + e.getMessage());
        }
    }

    /**
     * Opción 7: Actualizar un seguro existente.
     * No permite cambiar el vehículo asociado.
     */
    public void actualizarSeguro() {
        try {
            System.out.print("ID del seguro a actualizar: ");
            int id = Integer.parseInt(scanner.nextLine());

            SeguroVehicular s = seguroService.getById(id);
            if (s == null) {
                System.out.println("Seguro no encontrado.");
                return;
            }

            System.out.println("Deje vacío para mantener el valor actual.");

            System.out.print("Nueva aseguradora (" + s.getAseguradora() + "): ");
            String as = scanner.nextLine().trim();
            if (!as.isEmpty()) s.setAseguradora(as);

            System.out.print("Nueva cobertura (" + s.getCobertura() + "): ");
            String cStr = scanner.nextLine().trim();
            if (!cStr.isEmpty()) s.setCobertura(Cobertura.valueOf(cStr.toUpperCase()));

            System.out.print("Nuevo vencimiento (" + s.getVencimiento() + "): ");
            String vStr = scanner.nextLine().trim();
            if (!vStr.isEmpty()) s.setVencimiento(LocalDate.parse(vStr));

            seguroService.actualizar(s);
            System.out.println("Seguro actualizado correctamente.");

        } catch (Exception e) {
            System.err.println("Error al actualizar seguro: " + e.getMessage());
        }
    }

    /**
     * Opción 8: Eliminar un seguro (soft delete).
     */
    public void eliminarSeguro() {
        try {
            System.out.print("ID del seguro a eliminar: ");
            int id = Integer.parseInt(scanner.nextLine());

            seguroService.eliminar(id);
            System.out.println("Seguro eliminado correctamente (soft delete).");

        } catch (Exception e) {
            System.err.println("Error al eliminar seguro: " + e.getMessage());
        }
    }
}


