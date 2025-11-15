/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package tpprueba;

import DAO.SeguroVehicularDAO;
import Entities.Cobertura;
import Entities.SeguroVehicular;
import Service.SeguroVehicularServiceImpl;

import java.time.LocalDate;

public class TestSeguroService {

    public static void main(String[] args) {

        SeguroVehicularDAO dao = new SeguroVehicularDAO();
        SeguroVehicularServiceImpl service = new SeguroVehicularServiceImpl(dao);

        try {
            System.out.println("=== TEST: INSERTAR SEGURO ===");

            // Cambia este ID a un vehículo que exista y NO tenga seguro
            long idVehiculoAsociado = 7;   

            SeguroVehicular s = new SeguroVehicular();
            s.setAseguradora("Federación Patronal");
            s.setNroPoliza("POL-TEST-SERVICE-01");
            s.setCobertura(Cobertura.TODO_RIESGO);
            s.setVencimiento(LocalDate.of(2026, 5, 1));
            s.setIdVehiculo(idVehiculoAsociado);

            service.insertar(s);
            System.out.println("Seguro insertado con ID: " + s.getId());

            System.out.println("\n=== TEST: GET ALL ===");
            service.getAll().forEach(System.out::println);

            System.out.println("\n=== TEST: GET BY ID ===");
            SeguroVehicular buscado = service.getById((int) s.getId());
            System.out.println("Resultado: " + buscado);

            System.out.println("\n=== TEST: ACTUALIZAR ===");
            buscado.setAseguradora("La Segunda");
            buscado.setCobertura(Cobertura.RC);
            service.actualizar(buscado);
            System.out.println("Seguro actualizado.");
            System.out.println(service.getById((int) buscado.getId()));

            System.out.println("\n=== TEST: ELIMINAR ===");
            service.eliminar((int) buscado.getId());
            System.out.println("Seguro eliminado (soft delete).");

            System.out.println("\n=== TEST FINAL: LISTAR ===");
            service.getAll().forEach(System.out::println);

        } catch (Exception e) {
            System.err.println("ERROR EN EL TEST: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


