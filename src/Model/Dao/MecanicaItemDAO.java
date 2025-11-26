/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Model.Dao;

import java.util.List;
public interface MecanicaItemDAO {
    void insert(String dominio, int repuestoId, java.math.BigDecimal cantidad, java.math.BigDecimal precioUnit, java.math.BigDecimal subtotal);
    void delete(int id);
    java.util.List<Object[]> findByVehiculo(String dominio);
}
