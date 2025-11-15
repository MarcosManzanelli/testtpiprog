/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package tpprueba;

import DAO.VehiculoDAO;
import Entities.Vehiculo;
import Service.VehiculoServiceImpl;

public class TestService {
     public static void main(String[] args) {

         VehiculoDAO vehiculoDAO = new VehiculoDAO();
        VehiculoServiceImpl service = new VehiculoServiceImpl(vehiculoDAO);

        try {
            Vehiculo v = new Vehiculo();
            v.setDominio("QQQ123");
            v.setMarca("Ford");
            v.setModelo("Fiesta");
            v.setAnio(2020);
            v.setNroChasis("CHASIS-FORD-01");

            service.insertar(v);
            System.out.println("Insertado con ID: " + v.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

