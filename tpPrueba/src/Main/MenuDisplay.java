/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Main;


/**
 * Clase utilitaria para mostrar el menú principal del sistema.
 *
 * Responsabilidades:
 * - Mostrar de forma clara todas las opciones disponibles.
 * - No contiene lógica de negocio ni lectura de datos.
 * - Es utilizada por AppMenu para mostrar el menú antes de leer opciones.
 *
 * Patrón: Utility Class (métodos estáticos, sin estado).
 */
public class MenuDisplay {

    /**
     * Muestra el menú principal de la aplicación.
     *
     * Opciones de Vehículos (1–4):
     * 1. Crear vehículo
     * 2. Listar vehículos
     * 3. Actualizar vehículo
     * 4. Eliminar vehículo (soft delete)
     *
     * Opciones de Seguros (5–8):
     * 5. Crear seguro vehicular
     * 6. Listar seguros
     * 7. Actualizar seguro vehicular
     * 8. Eliminar seguro vehicular (soft delete)
     *
     * Opción de salida:
     * 0. Salir del sistema
     *
     * IMPORTANTE:
     * - Este método solo imprime texto.
     * - La lectura de opciones la maneja AppMenu.
     */
    public static void mostrarMenuPrincipal() {
        System.out.println("\n========= MENU PRINCIPAL =========");
        System.out.println("1. Crear vehículo");
        System.out.println("2. Listar vehículos");
        System.out.println("3. Actualizar vehículo");
        System.out.println("4. Eliminar vehículo");
        System.out.println("----------------------------------");
        System.out.println("5. Crear seguro vehicular");
        System.out.println("6. Listar seguros vehiculares");
        System.out.println("7. Actualizar seguro vehicular");
        System.out.println("8. Eliminar seguro vehicular");
        System.out.println("----------------------------------");
        System.out.println("0. Salir");
        System.out.print("Ingrese una opción: ");
    }
}

