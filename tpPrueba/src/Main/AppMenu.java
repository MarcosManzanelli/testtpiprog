/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Main;


import DAO.SeguroVehicularDAO;
import DAO.VehiculoDAO;
import Entities.SeguroVehicular;
import Entities.Vehiculo;
import Service.GenericService;
import Service.SeguroVehicularServiceImpl;
import Service.VehiculoServiceImpl;


import java.util.Scanner;

/**
 * Orquestador principal del menú de la aplicación.
 * Responsable de coordinar el ciclo de vida completo de la interfaz por consola
 * y de construir la cadena de dependencias (DAO → Service → MenuHandler).
 *
 * Responsabilidades:
 * - Crear una única instancia de Scanner para toda la aplicación
 *   (evita múltiples lecturas concurrentes de System.in).
 *
 * - Inicializar los servicios de negocio:
 *   • VehiculoServiceImpl (usa VehiculoDAO)
 *   • SeguroVehicularServiceImpl (usa SeguroVehicularDAO)
 *
 * - Crear MenuHandler e inyectarle Scanner + Services
 *   siguiendo el patrón de Inversión de Dependencias.
 *
 * - Ejecutar el loop principal del menú:
 *     1. Mostrar opciones (MenuDisplay)
 *     2. Leer la entrada del usuario
 *     3. Parsear la opción seleccionada
 *     4. Delegar la operación a MenuHandler
 *
 * - Manejar entradas inválidas:
 *   • NumberFormatException si el usuario ingresa texto en lugar de números
 *   • Mantener la aplicación activa hasta que se elija "0 - Salir"
 *
 * Arquitectura (4 capas):
 *   AppMenu (controlador general)
 *       ↓
 *   MenuHandler (capa de presentación)
 *       ↓
 *   Services (reglas de negocio, validaciones)
 *       ↓
 *   DAO (JDBC + SQL directo)
 *       ↓
 *   Base de Datos MySQL
 *
 * Patrón aplicado:
 * - Dependency Injection manual: AppMenu crea dependencias y las pasa “de arriba hacia abajo”.
 * - Application Controller: controla el flujo general de ejecución.
 *
 * Opción "0":
 * - Setea running = false
 * - Cierra Scanner
 * - Termina la ejecución de forma segura
 *
 * Esta clase NO contiene lógica de negocio ni validaciones.
 * Su único propósito es coordinar y delegar.
 */
public class AppMenu {

    private final Scanner scanner;
    private final MenuHandler menuHandler;
    private boolean running;

    public AppMenu() {
        this.scanner = new Scanner(System.in);

        // === DAO ===
        VehiculoDAO vehiculoDAO = new VehiculoDAO();
        SeguroVehicularDAO seguroDAO = new SeguroVehicularDAO();

        // === SERVICES ===
        GenericService<Vehiculo> vehiculoService = new VehiculoServiceImpl(vehiculoDAO);
        GenericService<SeguroVehicular> seguroService = new SeguroVehicularServiceImpl(seguroDAO);

        // === HANDLER (UI) ===
        this.menuHandler = new MenuHandler(scanner, vehiculoService, seguroService);

        this.running = true;
    }

    public static void main(String[] args) {
        AppMenu app = new AppMenu();
        app.run();
    }

    /**
     * Loop principal del menú.
     * Lee la opción ingresada, la valida y la procesa.
     */
    public void run() {
        while (running) {
            try {
                MenuDisplay.mostrarMenuPrincipal();
                int opcion = Integer.parseInt(scanner.nextLine());
                processOption(opcion);

            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, ingrese un número.");
            }
        }

        scanner.close();
    }

    /**
     * Procesa cada opción seleccionada por el usuario.
     * Delegación directa al MenuHandler.
     */
    private void processOption(int opcion) {
        switch (opcion) {
            case 1 -> menuHandler.crearVehiculo();
            case 2 -> menuHandler.listarVehiculos();
            case 3 -> menuHandler.actualizarVehiculo();
            case 4 -> menuHandler.eliminarVehiculo();

            case 5 -> menuHandler.crearSeguro();
            case 6 -> menuHandler.listarSeguros();
            case 7 -> menuHandler.actualizarSeguro();
            case 8 -> menuHandler.eliminarSeguro();

            case 0 -> {
                System.out.println("Saliendo...");
                running = false;
            }

            default -> System.out.println("Opción no válida.");
        }
    }
}


