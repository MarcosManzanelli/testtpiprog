
package tpprueba;

import DAO.SeguroVehicularDAO;
import DAO.VehiculoDAO;
import Entities.Cobertura;
import Entities.SeguroVehicular;
import Entities.Vehiculo;
import java.time.LocalDate;



/**
 *
 * @author Charly Cimino
 * Aprendé más Java en mi canal: https://www.youtube.com/c/CharlyCimino
 * Encontrá más código en mi repo de GitHub: https://github.com/CharlyCimino
 */
public class TestDao {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
 /* VehiculoDAO dao = new VehiculoDAO();

        try {
            // ===== PROBAR INSERTAR =====
            Vehiculo v = new Vehiculo();
            v.setDominio("LÑO579");
            v.setMarca("Toyota");
            v.setModelo("Corolla");
            v.setAnio(2020);
            v.setNroChasis("CHASIS-00010");

            dao.insertar(v);

            System.out.println("Vehículo insertado con ID: " + v.getId());

            // ===== PROBAR LISTAR =====
            System.out.println("\n=== Lista de vehículos ===");
            dao.getAll().forEach(System.out::println);

            // ===== PROBAR BUSCAR POR ID =====
            Vehiculo buscado = dao.getById((int) v.getId());
            System.out.println("\nVehículo buscado por ID:");
            System.out.println(buscado);

            // ===== PROBAR ACTUALIZAR =====
            v.setModelo("Corolla XEI");
            dao.actualizar(v);
            System.out.println("\nVehículo actualizado:");
            System.out.println(dao.getById((int)v.getId()));

            // ===== PROBAR ELIMINAR (soft delete) =====
            dao.eliminar((int)v.getId());
            System.out.println("\nVehículo eliminado (soft delete).");

            System.out.println("\nLista después de eliminar:");
            dao.getAll().forEach(System.out::println);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
*/
       //====SEGURO VEHICULAR===
           /* SeguroVehicularDAO dao = new SeguroVehicularDAO();

        try {
            // ===== PROBAR INSERT =====
            SeguroVehicular s = new SeguroVehicular();
            s.setAseguradora("Federación Patronal");
            s.setNroPoliza("POL-TEST-10");
            s.setCobertura(Cobertura.TODO_RIESGO);
            s.setVencimiento(LocalDate.of(2026, 7, 15));

            // ️ IMPORTANTE:Poner un idVehiculo que EXISTA y que NO tenga seguro
            s.setIdVehiculo(11);

            dao.insertar(s);

            System.out.println("Seguro insertado con ID: " + s.getId());

            // ===== PROBAR GETALL =====
            System.out.println("\n=== LISTA DE SEGUROS ===");
            dao.getAll().forEach(System.out::println);

            // ===== PROBAR GET BY ID =====
            SeguroVehicular buscado = dao.getById((int) s.getId());
            System.out.println("\nSeguro obtenido por ID:");
            System.out.println(buscado);

            // ===== PROBAR GET BY VEHICULO =====
            SeguroVehicular porVehiculo = dao.getByVehiculoId(s.getIdVehiculo());
            System.out.println("\nSeguro por idVehiculo:");
            System.out.println(porVehiculo);

            // ===== PROBAR ACTUALIZAR =====
            s.setAseguradora("La Segunda");
            dao.actualizar(s);

            System.out.println("\nSeguro actualizado:");
            System.out.println(dao.getById((int) s.getId()));

            // ===== PROBAR ELIMINAR (soft delete) =====
            dao.eliminar((int) s.getId());
            System.out.println("\nSeguro eliminado (soft delete).");

            System.out.println("\nLista después de eliminar:");
            dao.getAll().forEach(System.out::println);

        } catch (Exception e) {
            e.printStackTrace();
        }
*/
    }
         
    }


