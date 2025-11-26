/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Model.Dao;

import java.math.BigDecimal;
import java.util.List;

public interface PresupuestosDAO {
    List<String> vehiculosConItems();
    List<Object[]> itemsPorVehiculo(String dominio);
    
    BigDecimal totalChapa(String dominio);
    BigDecimal totalMecanica(String dominio);
    
    void asegurarPresupuesto(String dominio);
    void actualizarTotales(String dominio, BigDecimal tChapa, BigDecimal tMec);
    String obtenerEstado(String dominio);
    void marcarCompleto(String dominio);
}
